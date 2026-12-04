package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.data.builder.MobConversionRecipeBuilder;
import com.chinaex123.mob_jar.init.MJItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    protected void buildRecipes(@NotNull RecipeOutput output) {
        modRecipes(output);
        mobConversionRecipes(output);
    }

    /** 原版配方 */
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
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MJItems.MOB_GROWTH_JAR.get())
                .pattern("EEE")
                .pattern("CAD")
                .pattern("BBB")
                .define('A', MJItems.MOB_JAR)
                .define('B', ItemTags.WOOL)
                .define('C', Items.GOLDEN_APPLE)
                .define('D', Items.GOLDEN_CARROT)
                .define('E', Tags.Items.CROPS_WHEAT)
                .unlockedBy(getHasName(MJItems.MOB_JAR), has(MJItems.MOB_JAR))
                .unlockedBy(getHasName(Items.WHITE_WOOL), has(ItemTags.WOOL))
                .unlockedBy(getHasName(Items.GOLDEN_APPLE), has(Items.GOLDEN_APPLE))
                .unlockedBy(getHasName(Items.GOLDEN_CARROT), has(Items.GOLDEN_CARROT))
                .unlockedBy(getHasName(Items.WHEAT), has(Tags.Items.CROPS_WHEAT))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MJItems.MOB_CONVERSION_JAR.get())
                .pattern("BBB")
                .pattern("BAB")
                .pattern("BBB")
                .define('A', MJItems.MOB_JAR.get())
                .define('B', Items.ENDER_PEARL)
                .unlockedBy(getHasName(MJItems.MOB_JAR.get()), has(MJItems.MOB_JAR.get()))
                .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                .save(output);
    }

    /** 生物转换配方 */
    private void mobConversionRecipes(RecipeOutput output) {

        // 僵尸村民 + 金苹果 + 虚弱药水 + 180秒 → 无业村民。
        MobConversionRecipeBuilder.conversion(EntityType.ZOMBIE_VILLAGER, EntityType.VILLAGER)
                .requires(Items.GOLDEN_APPLE)
                .requiresPotion(Items.POTION, MobEffects.WEAKNESS)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/zombie_villager_weakness"));
        // 末影人 + 爆裂紫颂果 + 180秒 → 潜影贝。
        MobConversionRecipeBuilder.conversion(EntityType.ENDERMAN, EntityType.SHULKER)
                .requires(Items.POPPED_CHORUS_FRUIT)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/enderman_to_shulker"));
        // 僵尸 + 海晶砂粒 + 海晶碎片 + 180秒 → 溺尸。
        MobConversionRecipeBuilder.conversion(EntityType.ZOMBIE, EntityType.DROWNED)
                .requires(Items.PRISMARINE_CRYSTALS)
                .requires(Items.PRISMARINE_SHARD)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/zombie_to_drowned"));
        // 僵尸 + 8个沙子 + 180秒 → 尸壳。
        MobConversionRecipeBuilder.conversion(EntityType.ZOMBIE, EntityType.HUSK)
                .requires(Items.SAND, 8)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/zombie_to_husk"));
        // 溺尸 + 伤害药水 + 180秒 → 僵尸。
        MobConversionRecipeBuilder.conversion(EntityType.DROWNED, EntityType.ZOMBIE)
                .requiresPotion(Items.POTION, MobEffects.HARM)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/drowned_to_zombie"));
        // 尸壳 + 伤害药水 + 180秒 → 僵尸。
        MobConversionRecipeBuilder.conversion(EntityType.HUSK, EntityType.ZOMBIE)
                .requiresPotion(Items.POTION, MobEffects.HARM)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/husk_to_zombie"));
        // 溺尸 + 8个沙子 + 180秒 → 尸壳。
        MobConversionRecipeBuilder.conversion(EntityType.DROWNED, EntityType.HUSK)
                .requires(Items.SAND, 8)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/drowned_to_husk"));
        // 尸壳 + 海晶砂粒 + 海晶碎片 + 180秒 → 溺尸。
        MobConversionRecipeBuilder.conversion(EntityType.HUSK, EntityType.DROWNED)
                .requires(Items.PRISMARINE_CRYSTALS)
                .requires(Items.PRISMARINE_SHARD)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/husk_to_drowned"));
        // 骷髅 + 雪球 + 180秒 → 流浪者。
        MobConversionRecipeBuilder.conversion(EntityType.SKELETON, EntityType.STRAY)
                .requires(Items.SNOWBALL)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/skeleton_to_stray"));
        // 流浪者 + 伤害药水 + 180秒 → 骷髅。
        MobConversionRecipeBuilder.conversion(EntityType.STRAY, EntityType.SKELETON)
                .requiresPotion(Items.POTION, MobEffects.HARM)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/stray_to_skeleton"));
        // 史莱姆 + 250mB岩浆 + 180秒 → 岩浆怪。
        MobConversionRecipeBuilder.conversion(EntityType.SLIME, EntityType.MAGMA_CUBE)
                .fluid(new FluidStack(Fluids.LAVA, 250))
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/slime_to_magma_cube"));
        // 岩浆怪 + 250mB牛奶 + 180秒 → 史莱姆。
        MobConversionRecipeBuilder.conversion(EntityType.MAGMA_CUBE, EntityType.SLIME)
                .fluid(new FluidStack(NeoForgeMod.MILK.get(), 250))
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/magma_cube_to_slime"));
        // 烈焰人 + 岩浆膏 + 180秒 → 旋风人。
        MobConversionRecipeBuilder.conversion(EntityType.BLAZE, EntityType.BREEZE)
                .requires(Items.MAGMA_CREAM)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/blaze_to_breeze"));
        // 旋风人 + 250mB岩浆 + 180秒 → 烈焰人。
        MobConversionRecipeBuilder.conversion(EntityType.BREEZE, EntityType.BLAZE)
                .fluid(new FluidStack(Fluids.LAVA, 250))
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/breeze_to_blaze"));
        // 猪灵 + 8个腐肉 + 180秒 → 僵尸猪灵。
        MobConversionRecipeBuilder.conversion(EntityType.PIGLIN, EntityType.ZOMBIFIED_PIGLIN)
                .requires(Items.ROTTEN_FLESH, 8)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/piglin_to_zombified_piglin"));
        // 僵尸猪灵 + 8个金块 + 180秒 → 猪灵。
        MobConversionRecipeBuilder.conversion(EntityType.ZOMBIFIED_PIGLIN, EntityType.PIGLIN)
                .requires(Items.GOLD_BLOCK, 8)
                .time(180)
                .consume(true)
                .save(output, MobJar.id("mob_conversion/zombified_piglin_to_piglin"));
    }

}
