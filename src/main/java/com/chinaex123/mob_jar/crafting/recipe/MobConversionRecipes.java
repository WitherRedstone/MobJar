package com.chinaex123.mob_jar.crafting.recipe;

import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

public final class MobConversionRecipes {

    private MobConversionRecipes() {
    }

    public static List<MobConversionRecipe> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(MJRecipes.MOB_CONVERSION_TYPE)
                .stream().map(RecipeHolder::value).toList();
    }

    public static Optional<MobConversionRecipe> findForEntity(Level level, String entityId) {
        return all(level).stream()
                .filter(recipe -> recipe.inputEntity().toString().equals(entityId))
                .findFirst();
    }

    public static List<MobConversionRecipe> findForMob(Level level, StoredMob mob) {
        return all(level).stream().filter(recipe -> recipe.matchesInput(mob)).toList();
    }

    public static Optional<MobConversionRecipe> findMatching(Level level, StoredMob mob,
            List<ItemStack> inputs, FluidStack fluid) {
        MobConversionRecipe.Input input = new MobConversionRecipe.Input(mob, inputs, fluid);
        return all(level).stream().filter(recipe -> recipe.matches(input, level)).findFirst();
    }
}
