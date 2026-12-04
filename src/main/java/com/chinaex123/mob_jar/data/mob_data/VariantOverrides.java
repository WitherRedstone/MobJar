package com.chinaex123.mob_jar.data.mob_data;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;

import java.util.*;

/**
 * 数据驱动的变种显示名覆盖层。
 *
 * <p>规则文件放在资源包的 {@code assets/<namespace>/variants/*.json}。
 * 每条规则通过实体类型、NBT 路径和值匹配，命中后使用规则里的翻译键。
 * 这是“覆盖层”：没有命中时仍回退到 {@link MobVariants} 的自动解析。</p>
 *
 * <p>规则示例：</p>
 * <pre>{@code
 * [
 *   {
 *     "entity": "mymod:beast",
 *     "path": "Variant",
 *     "value": "fire",
 *     "name": "mymod.variant.beast.fire",
 *     "fallback": "Fire"
 *   }
 * ]
 * }</pre>
 */
public final class VariantOverrides {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    private static volatile Map<ResourceLocation, List<Rule>> typedRules = Map.of();
    private static volatile List<Rule> wildcardRules = List.of();

    public static final SimpleJsonResourceReloadListener LISTENER = new Listener();

    private VariantOverrides() {
    }

    public static Component resolve(CompoundTag data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        Optional<EntityType<?>> type = EntityType.by(data);
        if (type.isEmpty()) {
            return null;
        }

        Component result = resolve(typedRules.get(EntityType.getKey(type.get())), data);
        return result != null ? result : resolve(wildcardRules, data);
    }

    private static Component resolve(List<Rule> rules, CompoundTag data) {
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        for (Rule rule : rules) {
            Tag tag = getPath(data, rule.path());
            if (tag != null && rule.matches(tag)) {
                String fallback = rule.fallback() != null
                        ? rule.fallback()
                        : fallbackFor(rule.value());
                return Component.translatableWithFallback(rule.translation(), fallback);
            }
        }
        return null;
    }

    private static Tag getPath(CompoundTag data, String path) {
        Tag current = data;
        for (String part : path.split("\\.")) {
            if (!(current instanceof CompoundTag compound)) {
                return null;
            }
            current = compound.get(part);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private static String fallbackFor(JsonPrimitive value) {
        String raw = value.getAsString();
        int colon = raw.indexOf(':');
        if (colon >= 0) {
            raw = raw.substring(colon + 1);
        }
        return MobVariants.pretty(raw);
    }

    private static void apply(Map<ResourceLocation, JsonElement> objects) {
        Map<ResourceLocation, List<Rule>> loaded = new HashMap<>();
        List<Rule> wildcard = new ArrayList<>();
        int count = 0;

        for (ResourceLocation file : objects.keySet().stream().sorted().toList()) {
            JsonElement root = objects.get(file);
            JsonArray array = asArray(root);
            if (array == null) {
                LOGGER.warn("Variant override file {} must contain a JSON array or an object with a 'rules' array", file);
                continue;
            }

            for (JsonElement element : array) {
                try {
                    Rule rule = parse(element);
                    if (rule.entity() == null) {
                        wildcard.add(rule);
                    } else {
                        loaded.computeIfAbsent(rule.entity(), key -> new ArrayList<>()).add(rule);
                    }
                    count++;
                } catch (RuntimeException exception) {
                    LOGGER.warn("Skipping invalid variant override in {}", file, exception);
                }
            }
        }

        Map<ResourceLocation, List<Rule>> frozen = new HashMap<>();
        loaded.forEach((entity, rules) -> frozen.put(entity, List.copyOf(rules)));
        typedRules = Map.copyOf(frozen);
        wildcardRules = List.copyOf(wildcard);
        LOGGER.info("Loaded {} variant override rules", count);
    }

    private static JsonArray asArray(JsonElement root) {
        if (root == null) {
            return null;
        }
        if (root.isJsonArray()) {
            return root.getAsJsonArray();
        }
        if (root.isJsonObject()) {
            JsonElement rules = root.getAsJsonObject().get("rules");
            return rules != null && rules.isJsonArray() ? rules.getAsJsonArray() : null;
        }
        return null;
    }

    private static Rule parse(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("Rule must be a JSON object");
        }
        JsonObject object = element.getAsJsonObject();

        String entityString = requiredString(object, "entity");
        ResourceLocation entity;
        if ("*".equals(entityString)) {
            entity = null;
        } else {
            entity = ResourceLocation.tryParse(entityString);
            if (entity == null) {
                throw new IllegalArgumentException("Invalid entity id: " + entityString);
            }
        }

        String path = requiredString(object, "path");
        String translation = requiredString(object, "name");
        String fallback = optionalString(object, "fallback");

        JsonElement valueElement = object.get("value");
        if (valueElement == null || !valueElement.isJsonPrimitive()) {
            throw new IllegalArgumentException("Missing primitive 'value'");
        }

        return new Rule(entity, path, valueElement.getAsJsonPrimitive(), translation, fallback);
    }

    private static String requiredString(JsonObject object, String key) {
        String value = optionalString(object, key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing string field '" + key + "'");
        }
        return value;
    }

    private static String optionalString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            return null;
        }
        return element.getAsString();
    }

    private static boolean sameId(String expected, String actual) {
        if (expected.equals(actual)) {
            return true;
        }
        return stripNamespace(expected).equals(stripNamespace(actual));
    }

    private static String stripNamespace(String value) {
        int separator = value.indexOf(':');
        return separator >= 0 ? value.substring(separator + 1) : value;
    }

    private record Rule(
            ResourceLocation entity,
            String path,
            JsonPrimitive value,
            String translation,
            String fallback) {

        boolean matches(Tag tag) {
            if (this.value.isString()) {
                return tag instanceof StringTag string
                        && sameId(this.value.getAsString(), string.getAsString());
            }
            if (this.value.isNumber()) {
                return tag instanceof NumericTag number
                        && number.getAsDouble() == this.value.getAsDouble();
            }
            if (this.value.isBoolean()) {
                return tag instanceof NumericTag number
                        && (number.getAsInt() != 0) == this.value.getAsBoolean();
            }
            return false;
        }
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {

        private Listener() {
            super(GSON, "variants");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
            VariantOverrides.apply(objects);
        }
    }
}
