package com.chinaex123.mob_jar.data.mob_data;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.DyeColor;

import java.util.Locale;

public final class MobVariants {

    private static final String[] GENERIC_KEYS = {
            "variant", "Variant", "type", "Type", "skin", "Skin",
            "color", "Color", "profession", "Profession", "kind", "Kind", "breed", "Breed"
    };

    private MobVariants() {
    }

    public static MobVariant resolve(Entity entity, CompoundTag tag) {
        ResourceLocation entityType = EntityType.getKey(entity.getType());

        MobVariant variant = fromEntity(entity, entityType);
        if (variant != null && !variant.isEmpty()) {
            return variant;
        }
        return fromTag(entityType, tag);
    }

    private static MobVariant fromEntity(Entity entity, ResourceLocation entityType) {
        if (entity instanceof VillagerDataHolder holder) {
            VillagerProfession profession = holder.getVillagerData().getProfession();
            ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
            if (id != null) {
                return MobVariant.profession(entityType, id);
            }
        }

        if (entity instanceof Sheep sheep) {
            return MobVariant.dye(entityType, sheep.getColor());
        }

        if (entity instanceof Creeper creeper && creeper.isPowered()) {
            return MobVariant.text(entityType, "charged");
        }

        if (entity instanceof Panda panda) {
            return fromValue(entityType, panda.getVariant());
        }

        if (entity instanceof Slime slime) {
            return MobVariant.text(entityType, sizeName(slime.getSize()));
        }

        if (entity instanceof VariantHolder<?> holder) {
            return fromValue(entityType, holder.getVariant());
        }

        return null;
    }

    private static MobVariant fromValue(ResourceLocation entityType, Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof java.util.Optional<?> optional) {
            return optional.map(inner -> fromValue(entityType, inner)).orElse(null);
        }

        if (value instanceof Holder<?> holder) {
            return holder.unwrapKey()
                    .map(key -> MobVariant.registry(entityType, key.location()))
                    .orElseGet(() -> MobVariant.text(entityType, holder.value().toString()));
        }

        if (value instanceof DyeColor color) {
            return MobVariant.dye(entityType, color);
        }

        if (value instanceof StringRepresentable representable) {
            return MobVariant.enumValue(entityType, representable.getSerializedName());
        }

        if (value instanceof Enum<?> enumValue) {
            return MobVariant.enumValue(entityType, enumValue.name().toLowerCase(Locale.ROOT));
        }

        if (value instanceof ResourceLocation id) {
            return MobVariant.registry(entityType, id);
        }

        if (value instanceof Number number) {
            return MobVariant.number(entityType, number.intValue());
        }

        if (value instanceof String text) {
            ResourceLocation id = text.indexOf(':') >= 0 ? ResourceLocation.tryParse(text) : null;
            return id != null ? MobVariant.registry(entityType, id) : MobVariant.text(entityType, text);
        }

        return MobVariant.text(entityType, String.valueOf(value));
    }

    private static MobVariant fromTag(ResourceLocation entityType, CompoundTag tag) {
        for (String key : GENERIC_KEYS) {
            MobVariant variant = readTagValue(entityType, key, tag);
            if (variant != null) {
                return variant;
            }
        }

        for (String key : tag.getAllKeys()) {
            if (isVariantKey(key)) {
                MobVariant variant = readTagValue(entityType, key, tag);
                if (variant != null) {
                    return variant;
                }
            }
        }
        return null;
    }

    private static boolean isVariantKey(String key) {
        String lower = key.toLowerCase(Locale.ROOT);
        return lower.equals("type") || lower.equals("color") || lower.equals("kind")
                || lower.contains("variant") || lower.contains("skin") || lower.contains("breed")
                || lower.contains("profession") || lower.contains("gene") || lower.contains("pattern");
    }

    private static MobVariant readTagValue(ResourceLocation entityType, String key, CompoundTag tag) {
        if (!tag.contains(key)) {
            return null;
        }

        int type = tag.getTagType(key);
        if (type == 8) {
            String value = tag.getString(key);
            if (value.isBlank()) {
                return null;
            }
            if (key.equalsIgnoreCase("profession")) {
                ResourceLocation id = value.indexOf(':') >= 0 ? ResourceLocation.tryParse(value) : null;
                return id == null ? MobVariant.text(entityType, value) : MobVariant.profession(entityType, id);
            }
            ResourceLocation id = value.indexOf(':') >= 0 ? ResourceLocation.tryParse(value) : null;
            return id == null ? MobVariant.text(entityType, value) : MobVariant.registry(entityType, id);
        }

        if (type == 3 || type == 4 || type == 1) {
            int numeric = tag.getInt(key);
            if (key.toLowerCase(Locale.ROOT).contains("color")
                    && numeric >= 0 && numeric < DyeColor.values().length) {
                return MobVariant.dye(entityType, DyeColor.byId(numeric));
            }
            return MobVariant.number(entityType, numeric);
        }

        if (type == 10) {
            CompoundTag child = tag.getCompound(key);
            for (String childKey : new String[]{"id", "name", "type", "variant"}) {
                if (child.contains(childKey, 8)) {
                    String value = child.getString(childKey);
                    ResourceLocation id = value.indexOf(':') >= 0 ? ResourceLocation.tryParse(value) : null;
                    return id == null ? MobVariant.text(entityType, value) : MobVariant.registry(entityType, id);
                }
            }
        }
        return null;
    }

    private static String sizeName(int size) {
        if (size <= 1) {
            return "small";
        }
        if (size == 2) {
            return "medium";
        }
        return "large";
    }

    public static MobVariant legacy(String entityId, String legacyKey) {
        ResourceLocation entityType = ResourceLocation.tryParse(entityId);
        if (entityType == null || legacyKey == null || legacyKey.isBlank()) {
            return MobVariant.EMPTY;
        }

        String path = entityType.getPath();
        String value = legacyKey.startsWith(path + ".") ? legacyKey.substring(path.length() + 1) : legacyKey;
        MobVariant.Kind kind = switch (path) {
            case "sheep", "shulker" -> MobVariant.Kind.DYE;
            case "villager", "zombie_villager" -> MobVariant.Kind.PROFESSION;
            case "slime", "magma_cube" -> MobVariant.Kind.TEXT;
            default -> MobVariant.Kind.ENUM;
        };
        return new MobVariant(entityType, kind, value);
    }

    public static void applyToTag(MobVariant variant, CompoundTag data) {
        if (variant == null || variant.isEmpty()) {
            return;
        }
        String path = variant.entityPath();
        String value = variant.value();
        switch (variant.kind()) {
            case DYE -> {
                for (DyeColor color : DyeColor.values()) {
                    if (color.getSerializedName().equals(value) || color.getName().equals(value)) {
                        data.putByte("Color", (byte) color.getId());
                        return;
                    }
                }
            }
            case PROFESSION -> {
                CompoundTag villagerData = data.contains("VillagerData", 10)
                        ? data.getCompound("VillagerData").copy()
                        : new CompoundTag();
                villagerData.putString("profession", value);
                villagerData.putInt("level", 1);
                if (!villagerData.contains("type")) {
                    villagerData.putString("type", "minecraft:plains");
                }
                data.put("VillagerData", villagerData);
            }
            case REGISTRY -> data.putString(switch (path) {
                case "tropical_fish" -> "Variant";
                default -> "variant";
            }, value);
            case NUMBER -> data.putInt(switch (path) {
                case "rabbit" -> "RabbitType";
                default -> "Variant";
            }, parseNumber(value));
            case ENUM, TEXT -> {
                if ("creeper".equals(path) && "charged".equals(value)) {
                    data.putBoolean("powered", true);
                    return;
                }
                data.putString(switch (path) {
                    case "fox", "mooshroom" -> "Type";
                    default -> "variant";
                }, value);
            }
        }
    }

    private static int parseNumber(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static String pretty(String variantKey) {
        if (variantKey == null || variantKey.isBlank()) {
            return "";
        }
        int dot = variantKey.lastIndexOf('.');
        String value = dot >= 0 ? variantKey.substring(dot + 1) : variantKey;
        if (value.startsWith("variant_")) {
            value = "variant " + value.substring("variant_".length());
        }
        String[] words = value.replace('_', ' ').trim().split("\\s+");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }
}
