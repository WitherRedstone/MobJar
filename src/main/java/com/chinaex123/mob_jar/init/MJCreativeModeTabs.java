package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJCreativeModeTabs {
    DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MobJar.MODID);

    DeferredHolder<CreativeModeTab, CreativeModeTab> MOB_JAR_TAB =
            CREATIVE_MODE_TABS.register("mob_jar", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(MJItems.MOB_JAR.get()))
                    .title(Component.translatable("itemGroup." + MobJar.MODID))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "cookery_main"))
                    .displayItems((parameters, output) -> addItems(output))
                    .build());

    private static void addItems(CreativeModeTab.Output output) {
        output.accept(MJItems.MOB_JAR.get());
        output.accept(MJItems.MOB_GROWTH_JAR.get());
        output.accept(MJItems.MOB_CONVERSION_JAR.get());
    }

    static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}
