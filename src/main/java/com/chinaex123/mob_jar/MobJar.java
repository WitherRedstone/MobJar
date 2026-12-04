package com.chinaex123.mob_jar;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.config.MJClientConfig;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.init.*;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import org.slf4j.Logger;

@Mod(MobJar.MODID)
public class MobJar {
    public static final String MODID = "mob_jar";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MobJar(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeMod.enableMilkFluid();
        modContainer.registerConfig(ModConfig.Type.CLIENT, MJClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, MJServerConfig.SPEC);
        MJBlocks.register(modEventBus);
        MJItems.register(modEventBus);
        MJBlockEntities.register(modEventBus);
        MJDataComponents.register(modEventBus);
        MJRecipes.register(modEventBus);
        MJEntities.register(modEventBus);
        MJCreativeModeTabs.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MJBlockEntities.MOB_JAR.get(),
                (blockEntity, side) -> blockEntity.getFluidHandler());
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> new FluidHandlerItemStack(MJDataComponents.FLUID,
                        stack, MobJarBlockEntity.FLUID_CAPACITY),
                MJItems.MOB_JAR.get(), MJItems.MOB_GROWTH_JAR.get(), MJItems.MOB_CONVERSION_JAR.get());
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }
}
