package com.chinaex123.mob_jar.data.mob_data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public record MobVariant(ResourceLocation entityType, Kind kind, String value) {

    private static final ResourceLocation EMPTY_TYPE = ResourceLocation.withDefaultNamespace("empty");

    public static final MobVariant EMPTY = new MobVariant(EMPTY_TYPE, Kind.TEXT, "");

    public static final Codec<Kind> KIND_CODEC = Codec.STRING.xmap(Kind::from, Kind::id);

    public static final StreamCodec<ByteBuf, Kind> KIND_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(Kind::from, Kind::id);

    private static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION_STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(ResourceLocation::parse, ResourceLocation::toString);

    public static final Codec<MobVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("entity").forGetter(MobVariant::entityType),
            KIND_CODEC.fieldOf("kind").forGetter(MobVariant::kind),
            Codec.STRING.fieldOf("value").forGetter(MobVariant::value)
    ).apply(instance, MobVariant::new));

    public static final StreamCodec<ByteBuf, MobVariant> STREAM_CODEC = StreamCodec.composite(
            RESOURCE_LOCATION_STREAM_CODEC, MobVariant::entityType,
            KIND_STREAM_CODEC, MobVariant::kind,
            ByteBufCodecs.STRING_UTF8, MobVariant::value,
            MobVariant::new);

    public MobVariant {
        entityType = entityType == null ? EMPTY_TYPE : entityType;
        kind = kind == null ? Kind.TEXT : kind;
        value = value == null ? "" : value;
    }

    public static MobVariant registry(ResourceLocation entityType, ResourceLocation variantId) {
        return new MobVariant(entityType, Kind.REGISTRY, variantId.toString());
    }

    public static MobVariant enumValue(ResourceLocation entityType, String serializedName) {
        return new MobVariant(entityType, Kind.ENUM, serializedName);
    }

    public static MobVariant dye(ResourceLocation entityType, net.minecraft.world.item.DyeColor color) {
        return new MobVariant(entityType, Kind.DYE, color.getSerializedName());
    }

    public static MobVariant profession(ResourceLocation entityType, ResourceLocation professionId) {
        return new MobVariant(entityType, Kind.PROFESSION, professionId.toString());
    }

    public static MobVariant number(ResourceLocation entityType, int number) {
        return new MobVariant(entityType, Kind.NUMBER, Integer.toString(number));
    }

    public static MobVariant text(ResourceLocation entityType, String text) {
        return new MobVariant(entityType, Kind.TEXT, text);
    }

    public boolean isEmpty() {
        return value == null || value.isBlank();
    }

    public String entityPath() {
        return entityType.getPath();
    }

    public String valuePath() {
        int colon = value.indexOf(':');
        return colon >= 0 ? value.substring(colon + 1) : value;
    }

    public String namespace() {
        int colon = value.indexOf(':');
        return colon > 0 ? value.substring(0, colon) : entityType.getNamespace();
    }

    public Component displayName() {
        if (isEmpty()) {
            return null;
        }

        String path = valuePath();
        String namespace = namespace();
        List<String> keys = new ArrayList<>();

        if (kind == Kind.DYE) {
            keys.add("color.minecraft." + path);
        }
        if (kind == Kind.PROFESSION) {
            keys.add("entity.minecraft.villager." + path);
            if (!"minecraft".equals(namespace)) {
                keys.add("entity." + namespace + ".villager." + path);
                keys.add(namespace + ".villager." + path);
            }
        }

        keys.add("mob_jar.variant." + entityPath() + "." + path);
        if (!"minecraft".equals(namespace)) {
            keys.add(namespace + ".variant." + entityPath() + "." + path);
            keys.add(namespace + ".variant." + path);
            keys.add(namespace + "." + entityPath() + "." + path);
            keys.add("entity." + namespace + "." + entityPath() + "." + path);
        }
        keys.add("variant." + namespace + "." + path);

        Language language = Language.getInstance();
        for (String key : keys) {
            if (language.has(key)) {
                return Component.translatableWithFallback(key, fallbackName());
            }
        }

        return Component.translatableWithFallback(keys.get(0), fallbackName());
    }

    private String fallbackName() {
        if (kind == Kind.NUMBER) {
            return "Variant " + value;
        }
        return MobVariants.pretty(valuePath());
    }

    public enum Kind {
        REGISTRY,
        ENUM,
        DYE,
        PROFESSION,
        NUMBER,
        TEXT;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Kind from(String id) {
            if (id != null) {
                for (Kind kind : values()) {
                    if (kind.id().equalsIgnoreCase(id)) {
                        return kind;
                    }
                }
            }
            return TEXT;
        }
    }
}
