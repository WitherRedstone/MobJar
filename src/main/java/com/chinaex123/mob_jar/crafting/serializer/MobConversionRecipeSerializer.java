package com.chinaex123.mob_jar.crafting.serializer;

import com.chinaex123.mob_jar.crafting.recipe.MobConversionIngredient;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

public final class MobConversionRecipeSerializer implements RecipeSerializer<MobConversionRecipe> {

    private static final MapCodec<MobConversionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("input").forGetter(MobConversionRecipe::inputEntity),
            Codec.BOOL.optionalFieldOf("input_baby").forGetter(MobConversionRecipe::inputBaby),
            Codec.STRING.optionalFieldOf("input_variant").forGetter(MobConversionRecipe::inputVariant),
            Codec.STRING.optionalFieldOf("input_profession").forGetter(MobConversionRecipe::inputProfession),
            CompoundTag.CODEC.optionalFieldOf("input_nbt").forGetter(MobConversionRecipe::inputNbt),
            ResourceLocation.CODEC.fieldOf("result").forGetter(MobConversionRecipe::resultEntity),
            CompoundTag.CODEC.optionalFieldOf("result_nbt").forGetter(MobConversionRecipe::resultNbt),
            ComponentSerialization.CODEC.optionalFieldOf("result_name").forGetter(MobConversionRecipe::resultName),
            Codec.STRING.optionalFieldOf("result_variant").forGetter(MobConversionRecipe::resultVariant),
            MobConversionIngredient.CODEC.listOf().optionalFieldOf("ingredients", List.of())
                    .forGetter(MobConversionRecipe::ingredients),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid").forGetter(MobConversionRecipe::fluid),
            Codec.INT.fieldOf("time").forGetter(MobConversionRecipe::time),
            Codec.BOOL.fieldOf("consume").forGetter(MobConversionRecipe::consume),
            Codec.INT.optionalFieldOf("experience", 0).forGetter(MobConversionRecipe::experience)
    ).apply(instance, MobConversionRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, MobConversionRecipe> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public void encode(RegistryFriendlyByteBuf buf, MobConversionRecipe recipe) {
                    ResourceLocation.STREAM_CODEC.encode(buf, recipe.inputEntity());
                    ByteBufCodecs.optional(ByteBufCodecs.BOOL).encode(buf, recipe.inputBaby());
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).encode(buf, recipe.inputVariant());
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).encode(buf, recipe.inputProfession());
                    ByteBufCodecs.optional(ByteBufCodecs.COMPOUND_TAG).encode(buf, recipe.inputNbt());
                    ResourceLocation.STREAM_CODEC.encode(buf, recipe.resultEntity());
                    ByteBufCodecs.optional(ByteBufCodecs.COMPOUND_TAG).encode(buf, recipe.resultNbt());
                    ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC).encode(buf, recipe.resultName());
                    ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).encode(buf, recipe.resultVariant());
                    MobConversionIngredient.STREAM_CODEC.apply(ByteBufCodecs.list())
                            .encode(buf, recipe.ingredients());
                    ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buf, recipe.fluid());
                    ByteBufCodecs.VAR_INT.encode(buf, recipe.time());
                    ByteBufCodecs.BOOL.encode(buf, recipe.consume());
                    ByteBufCodecs.VAR_INT.encode(buf, recipe.experience());
                }

                @Override
                public MobConversionRecipe decode(RegistryFriendlyByteBuf buf) {
                    return new MobConversionRecipe(
                            ResourceLocation.STREAM_CODEC.decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.BOOL).decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.COMPOUND_TAG).decode(buf),
                            ResourceLocation.STREAM_CODEC.decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.COMPOUND_TAG).decode(buf),
                            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC).decode(buf),
                            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8).decode(buf),
                            MobConversionIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf),
                            ByteBufCodecs.BOOL.decode(buf),
                            ByteBufCodecs.VAR_INT.decode(buf));
                }
            };

    @Override
    public MapCodec<MobConversionRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MobConversionRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
