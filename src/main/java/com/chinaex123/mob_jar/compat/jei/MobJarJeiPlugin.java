package com.chinaex123.mob_jar.compat.jei;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipes;
import com.chinaex123.mob_jar.data.mob_data.MobVariant;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItems;
import com.chinaex123.mob_jar.item.MobJarItem;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.*;

@JeiPlugin
public final class MobJarJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = MobJar.id("jei_plugin");

    private static final ISubtypeInterpreter<ItemStack> JAR_SUBTYPE = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            StoredMob mob = MobJarItem.getStoredMob(stack);
            return mob.isEmpty() ? null : mob.entityId();
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            StoredMob mob = MobJarItem.getStoredMob(stack);
            return mob.isEmpty() ? "" : mob.entityId();
        }
    };

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(MJItems.MOB_JAR.get(), JAR_SUBTYPE);
        registration.registerSubtypeInterpreter(MJItems.MOB_GROWTH_JAR.get(), JAR_SUBTYPE);
        registration.registerSubtypeInterpreter(MJItems.MOB_CONVERSION_JAR.get(), JAR_SUBTYPE);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new MobConversionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(MJItems.MOB_CONVERSION_JAR.get()),
                MobConversionRecipeCategory.TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(new ItemStack(MJItems.MOB_JAR.get()),
                Component.translatable("jei.mob_jar.mob_jar"));
        registration.addItemStackInfo(new ItemStack(MJItems.MOB_GROWTH_JAR.get()),
                Component.translatable("jei.mob_jar.mob_growth_jar"));
        registration.addItemStackInfo(new ItemStack(MJItems.MOB_CONVERSION_JAR.get()),
                Component.translatable("jei.mob_jar.mob_conversion_jar"));

        Level level = Minecraft.getInstance().level;
        if (level != null) {
            registration.addRecipes(MobConversionRecipeCategory.TYPE, MobConversionRecipes.all(level));
        }

        Set<ResourceLocation> seen = new HashSet<>();
        for (TypeEntry entry : candidateTypes()) {
            if (!seen.add(entry.id())) {
                continue;
            }

            StoredMob mob = displayMob(entry.id());
            if (mob.isEmpty()) {
                continue;
            }

            ItemStack jar = MobJarItem.createFilled(MJItems.MOB_JAR.get(), mob);
            registration.addItemStackInfo(jar,
                    MobJarJeiInfo.lines(entry.type(), entry.id(), false).toArray(Component[]::new));

            if (entry.babyCapable()) {
                ItemStack growthJar = MobJarItem.createFilled(MJItems.MOB_GROWTH_JAR.get(), mob);
                registration.addItemStackInfo(growthJar,
                        MobJarJeiInfo.lines(entry.type(), entry.id(), true).toArray(Component[]::new));
            }
        }
    }

    private static StoredMob displayMob(ResourceLocation id) {
        CompoundTag data = new CompoundTag();
        data.putString("id", id.toString());
        return new StoredMob(data, id.toString(), null, MobVariant.EMPTY, 1.0F, false);
    }

    private static List<TypeEntry> candidateTypes() {
        Level level = Minecraft.getInstance().level;
        List<TypeEntry> result = new ArrayList<>();

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (id == null || type == EntityType.PLAYER) {
                continue;
            }

            if (level == null) {
                if (type.getCategory() != MobCategory.MISC) {
                    result.add(new TypeEntry(id, type, false));
                }
                continue;
            }

            Entity entity;
            try {
                entity = type.create(level);
            } catch (RuntimeException | LinkageError ignored) {
                continue;
            }

            if (entity instanceof LivingEntity) {
                result.add(new TypeEntry(id, type, entity instanceof AgeableMob));
            } else if (entity instanceof PrimedTnt) {
                result.add(new TypeEntry(id, type, false));
            }
        }

        result.sort(Comparator.comparing(entry -> entry.id().toString()));
        return result;
    }

    private record TypeEntry(ResourceLocation id, EntityType<?> type, boolean babyCapable) {
    }
}
