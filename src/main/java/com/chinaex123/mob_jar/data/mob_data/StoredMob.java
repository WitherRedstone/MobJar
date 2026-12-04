package com.chinaex123.mob_jar.data.mob_data;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;
import java.util.function.Function;

public record StoredMob(
        CompoundTag entityData,
        String entityId,
        Component customName,
        MobVariant variant,
        float maxHealth,
        boolean baby) {

    public static final StoredMob EMPTY = new StoredMob(new CompoundTag(), "", null, MobVariant.EMPTY, 0.0F, false);

    private static final Codec<Either<MobVariant, String>> VARIANT_CODEC =
            Codec.either(MobVariant.CODEC, Codec.STRING);

    public StoredMob {
        entityData = entityData == null ? new CompoundTag() : entityData;
        entityId = entityId == null ? "" : entityId;
        variant = variant == null ? MobVariant.EMPTY : variant;
    }

    public static final Codec<StoredMob> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CompoundTag.CODEC.fieldOf("entity_data").forGetter(StoredMob::entityData),
            Codec.STRING.fieldOf("entity_id").forGetter(StoredMob::entityId),
            ComponentSerialization.CODEC.optionalFieldOf("custom_name").forGetter(mob -> Optional.ofNullable(mob.customName())),
            VARIANT_CODEC.optionalFieldOf("variant", Either.left(MobVariant.EMPTY))
                    .forGetter(mob -> Either.left(mob.variant())),
            Codec.FLOAT.optionalFieldOf("max_health", 1.0F).forGetter(StoredMob::maxHealth),
            Codec.BOOL.optionalFieldOf("baby", false).forGetter(StoredMob::baby)
    ).apply(instance, (entityData, entityId, customName, variant, maxHealth, baby) ->
            new StoredMob(entityData, entityId, customName.orElse(null),
                    variant.map(Function.identity(), legacy -> MobVariants.legacy(entityId, legacy)),
                    maxHealth, baby)));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoredMob> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.COMPOUND_TAG, StoredMob::entityData,
            ByteBufCodecs.STRING_UTF8, StoredMob::entityId,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), mob -> Optional.ofNullable(mob.customName()),
            MobVariant.STREAM_CODEC, StoredMob::variant,
            ByteBufCodecs.FLOAT, StoredMob::maxHealth,
            ByteBufCodecs.BOOL, StoredMob::baby,
            (entityData, entityId, customName, variant, maxHealth, baby) ->
                    new StoredMob(entityData, entityId, customName.orElse(null), variant, maxHealth, baby));

    public boolean isEmpty() {
        return this.entityId.isBlank() || this.entityData.isEmpty();
    }
}
