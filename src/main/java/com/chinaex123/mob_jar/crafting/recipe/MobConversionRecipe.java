package com.chinaex123.mob_jar.crafting.recipe;

import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;

public record MobConversionRecipe(
        ResourceLocation inputEntity,
        Optional<Boolean> inputBaby,
        Optional<String> inputVariant,
        Optional<String> inputProfession,
        Optional<CompoundTag> inputNbt,
        ResourceLocation resultEntity,
        Optional<CompoundTag> resultNbt,
        Optional<Component> resultName,
        Optional<String> resultVariant,
        List<MobConversionIngredient> ingredients,
        Optional<SizedFluidIngredient> fluid,
        int time,
        boolean consume,
        int experience) implements Recipe<MobConversionRecipe.Input> {

    public MobConversionRecipe {
        inputBaby = inputBaby == null ? Optional.empty() : inputBaby;
        inputVariant = inputVariant == null ? Optional.empty() : inputVariant;
        inputProfession = inputProfession == null ? Optional.empty() : inputProfession;
        inputNbt = inputNbt == null ? Optional.empty() : inputNbt;
        resultNbt = resultNbt == null ? Optional.empty() : resultNbt;
        resultName = resultName == null ? Optional.empty() : resultName;
        resultVariant = resultVariant == null ? Optional.empty() : resultVariant;
        ingredients = ingredients == null ? List.of() : List.copyOf(ingredients);
        fluid = fluid == null ? Optional.empty() : fluid;
        time = Math.max(1, time);
        experience = Math.max(0, experience);
    }

    public record Input(StoredMob mob, List<ItemStack> items, FluidStack fluid) implements RecipeInput {

        public Input {
            mob = mob == null ? StoredMob.EMPTY : mob;
            items = items == null ? List.of() : items;
            fluid = fluid == null ? FluidStack.EMPTY : fluid;
        }

        @Override
        public ItemStack getItem(int slot) {
            return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return this.items.size();
        }
    }

    @Override
    public boolean matches(MobConversionRecipe.Input input, Level level) {
        if (!this.matchesInput(input.mob())) {
            return false;
        }

        List<ItemStack> remaining = input.items().stream()
                .filter(stack -> !stack.isEmpty())
                .map(ItemStack::copy)
                .toList();
        for (MobConversionIngredient requirement : this.ingredients) {
            int needed = requirement.count();
            for (ItemStack stack : remaining) {
                if (needed <= 0) {
                    break;
                }
                if (!stack.isEmpty() && requirement.accepts(stack)) {
                    int taken = Math.min(needed, stack.getCount());
                    stack.shrink(taken);
                    needed -= taken;
                }
            }
            if (needed > 0) {
                return false;
            }
        }

        if (this.fluid.isPresent()) {
            return this.fluid.get().test(input.fluid());
        }
        return true;
    }

    public boolean matchesInput(StoredMob mob) {
        if (mob == null || mob.isEmpty() || !this.inputEntity.toString().equals(mob.entityId())) {
            return false;
        }
        if (this.inputBaby.isPresent() && this.inputBaby.get() != mob.baby()) {
            return false;
        }
        if (this.inputVariant.isPresent()) {
            String wanted = this.inputVariant.get();
            String value = mob.variant().value();
            if (!wanted.equals(value) && !wanted.equals(mob.variant().valuePath())) {
                return false;
            }
        }
        if (this.inputProfession.isPresent()) {
            CompoundTag villagerData = mob.entityData().getCompound("VillagerData");
            String profession = villagerData.getString("profession");
            String wanted = this.inputProfession.get();
            if (!wanted.equals(profession) && !wanted.equals(path(profession))) {
                return false;
            }
        }
        return this.inputNbt.isEmpty() || nbtMatches(this.inputNbt.get(), mob.entityData());
    }

    private static String path(String id) {
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(colon + 1) : id;
    }

    private static boolean nbtMatches(CompoundTag expected, CompoundTag actual) {
        if (expected.isEmpty()) {
            return true;
        }
        CompoundTag merged = actual.copy();
        merged.merge(expected);
        return merged.equals(actual);
    }

    @Override
    public ItemStack assemble(MobConversionRecipe.Input input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MJRecipes.MOB_CONVERSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return MJRecipes.MOB_CONVERSION_TYPE;
    }
}
