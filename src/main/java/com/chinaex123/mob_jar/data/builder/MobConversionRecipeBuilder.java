package com.chinaex123.mob_jar.data.builder;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionIngredient;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MobConversionRecipeBuilder {

    private final ResourceLocation inputEntity;
    private final ResourceLocation resultEntity;
    private final List<MobConversionIngredient> ingredients = new ArrayList<>();
    private Optional<Boolean> inputBaby = Optional.empty();
    private Optional<String> inputVariant = Optional.empty();
    private Optional<String> inputProfession = Optional.empty();
    private Optional<CompoundTag> inputNbt = Optional.empty();
    private Optional<CompoundTag> resultNbt = Optional.empty();
    private Optional<Component> resultName = Optional.empty();
    private Optional<String> resultVariant = Optional.empty();
    private Optional<SizedFluidIngredient> fluid = Optional.empty();
    private int time = 180;
    private boolean consume = true;
    private int experience;

    private MobConversionRecipeBuilder(ResourceLocation inputEntity, ResourceLocation resultEntity) {
        this.inputEntity = inputEntity;
        this.resultEntity = resultEntity;
    }

    public static MobConversionRecipeBuilder conversion(EntityType<?> input, EntityType<?> result) {
        return new MobConversionRecipeBuilder(idOf(input), idOf(result));
    }

    public static MobConversionRecipeBuilder conversion(ResourceLocation input, ResourceLocation result) {
        return new MobConversionRecipeBuilder(input, result);
    }

    public MobConversionRecipeBuilder inputBaby(boolean baby) {
        this.inputBaby = Optional.of(baby);
        return this;
    }

    public MobConversionRecipeBuilder inputVariant(String variant) {
        this.inputVariant = Optional.ofNullable(variant);
        return this;
    }

    public MobConversionRecipeBuilder inputProfession(String profession) {
        this.inputProfession = Optional.ofNullable(profession);
        return this;
    }

    public MobConversionRecipeBuilder inputNbt(CompoundTag nbt) {
        this.inputNbt = nbt == null ? Optional.empty() : Optional.of(nbt.copy());
        return this;
    }

    public MobConversionRecipeBuilder resultNbt(CompoundTag nbt) {
        this.resultNbt = nbt == null ? Optional.empty() : Optional.of(nbt.copy());
        return this;
    }

    public MobConversionRecipeBuilder resultName(Component name) {
        this.resultName = name == null ? Optional.empty() : Optional.of(name.copy());
        return this;
    }

    public MobConversionRecipeBuilder resultVariant(String variant) {
        this.resultVariant = variant == null ? Optional.empty() : Optional.of(variant);
        return this;
    }

    public MobConversionRecipeBuilder requires(ItemLike item) {
        return this.requires(Ingredient.of(item), 1, true, 1.0F, null);
    }

    public MobConversionRecipeBuilder requires(ItemLike item, int count) {
        return this.requires(Ingredient.of(item), count, true, 1.0F, null);
    }

    public MobConversionRecipeBuilder requires(TagKey<Item> tag) {
        return this.requires(Ingredient.of(tag), 1, true, 1.0F, null);
    }

    public MobConversionRecipeBuilder requires(Ingredient ingredient, int count) {
        return this.requires(ingredient, count, true, 1.0F, null);
    }

    public MobConversionRecipeBuilder requires(ItemLike item, int count, boolean consume, float chance) {
        return this.requires(Ingredient.of(item), count, consume, chance, null);
    }

    public MobConversionRecipeBuilder requiresPotion(ItemLike item, Holder<MobEffect> effect) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
        return this.requires(Ingredient.of(item), 1, true, 1.0F, id);
    }

    public MobConversionRecipeBuilder requires(Ingredient ingredient, int count,
            boolean consume, float chance, ResourceLocation effect) {
        this.ingredients.add(new MobConversionIngredient(
                ingredient, count, consume, chance, Optional.ofNullable(effect)));
        return this;
    }

    public MobConversionRecipeBuilder fluid(FluidStack fluid) {
        this.fluid = fluid == null || fluid.isEmpty()
                ? Optional.empty()
                : Optional.of(new SizedFluidIngredient(FluidIngredient.single(fluid), fluid.getAmount()));
        return this;
    }

    public MobConversionRecipeBuilder fluid(TagKey<Fluid> tag, int amount) {
        this.fluid = Optional.of(new SizedFluidIngredient(FluidIngredient.tag(tag), amount));
        return this;
    }

    public MobConversionRecipeBuilder fluids(FluidStack... fluids) {
        this.fluid = fluids == null || fluids.length == 0
                ? Optional.empty()
                : Optional.of(new SizedFluidIngredient(
                        FluidIngredient.of(fluids), fluids[0].getAmount()));
        return this;
    }

    public MobConversionRecipeBuilder fluid(SizedFluidIngredient fluid) {
        this.fluid = fluid == null ? Optional.empty() : Optional.of(fluid);
        return this;
    }

    public MobConversionRecipeBuilder time(int seconds) {
        this.time = Math.max(1, seconds);
        return this;
    }

    public MobConversionRecipeBuilder consume(boolean consume) {
        this.consume = consume;
        return this;
    }

    public MobConversionRecipeBuilder experience(int experience) {
        this.experience = Math.max(0, experience);
        return this;
    }

    public MobConversionRecipe build() {
        return new MobConversionRecipe(
                this.inputEntity,
                this.inputBaby,
                this.inputVariant,
                this.inputProfession,
                this.inputNbt,
                this.resultEntity,
                this.resultNbt,
                this.resultName,
                this.resultVariant,
                this.ingredients,
                this.fluid,
                this.time,
                this.consume,
                this.experience);
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        output.accept(id, this.build(), null);
    }

    public void save(RecipeOutput output) {
        this.save(output, MobJar.id("mob_conversion/" + this.inputEntity.getPath()));
    }

    private static ResourceLocation idOf(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }
}
