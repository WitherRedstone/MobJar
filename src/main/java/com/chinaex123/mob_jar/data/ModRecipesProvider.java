package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.init.MJItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    protected void buildRecipes(@NotNull RecipeOutput output) {
        modRecipes(output);
    }

    /** 模组配方 */
    private void modRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MJItems.MOB_JAR.get())
                .pattern("CCC")
                .pattern("BAB")
                .pattern("BBB")
                .define('A', Items.GLASS_BOTTLE)
                .define('B', Tags.Items.GLASS_BLOCKS)
                .define('C', ItemTags.WOODEN_SLABS)
                .unlockedBy(getHasName(Items.GLASS_BOTTLE), has(Items.GLASS_BOTTLE))
                .unlockedBy(getHasName(Items.GLASS), has(Tags.Items.GLASS_BLOCKS))
                .unlockedBy(getHasName(Items.OAK_SLAB), has(ItemTags.WOODEN_SLABS))
                .save(output);
    }

}
