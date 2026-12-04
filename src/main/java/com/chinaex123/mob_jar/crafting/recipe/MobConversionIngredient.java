package com.chinaex123.mob_jar.crafting.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public record MobConversionIngredient(
        Ingredient ingredient,
        int count,
        boolean consume,
        float consumeChance,
        Optional<ResourceLocation> effect) {

    public static final Codec<MobConversionIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(MobConversionIngredient::ingredient),
            Codec.INT.optionalFieldOf("count", 1).forGetter(MobConversionIngredient::count),
            Codec.BOOL.optionalFieldOf("consume", true).forGetter(MobConversionIngredient::consume),
            Codec.FLOAT.optionalFieldOf("consume_chance", 1.0F)
                    .forGetter(MobConversionIngredient::consumeChance),
            ResourceLocation.CODEC.optionalFieldOf("effect").forGetter(MobConversionIngredient::effect)
    ).apply(instance, MobConversionIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MobConversionIngredient> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, MobConversionIngredient::ingredient,
                    ByteBufCodecs.VAR_INT, MobConversionIngredient::count,
                    ByteBufCodecs.BOOL, MobConversionIngredient::consume,
                    ByteBufCodecs.FLOAT, MobConversionIngredient::consumeChance,
                    ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), MobConversionIngredient::effect,
                    MobConversionIngredient::new);

    public MobConversionIngredient {
        count = Math.max(1, count);
        consumeChance = Math.clamp(consumeChance, 0.0F, 1.0F);
        effect = effect == null ? Optional.empty() : effect;
    }

    public boolean accepts(ItemStack stack) {
        if (!this.ingredient.test(stack)) {
            return false;
        }
        if (this.effect.isEmpty()) {
            return true;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        ResourceLocation wanted = this.effect.get();
        for (var effect : contents.getAllEffects()) {
            if (wanted.equals(BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()))) {
                return true;
            }
        }
        return false;
    }

    public boolean shouldConsume(RandomSource random) {
        return this.consume && (this.consumeChance >= 1.0F || random.nextFloat() < this.consumeChance);
    }
}
