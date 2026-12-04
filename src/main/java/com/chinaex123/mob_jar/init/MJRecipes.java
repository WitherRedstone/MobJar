package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipe;
import com.chinaex123.mob_jar.crafting.serializer.MobConversionRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJRecipes {
    DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MobJar.MODID);

    /** 生物转换配方类型 */
    RecipeType<MobConversionRecipe> MOB_CONVERSION_TYPE = RecipeType.simple(MobJar.id("mob_conversion"));

    DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MobConversionRecipe>> MOB_CONVERSION_SERIALIZER =
            SERIALIZERS.register("mob_conversion", MobConversionRecipeSerializer::new);

    static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}
