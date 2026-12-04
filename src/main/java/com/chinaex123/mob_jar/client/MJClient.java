package com.chinaex123.mob_jar.client;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.client.render.MobJarItemRenderer;
import com.chinaex123.mob_jar.client.render.MobJarRenderer;
import com.chinaex123.mob_jar.client.render.ThrownTntRenderer;
import com.chinaex123.mob_jar.data.mob_data.VariantOverrides;
import com.chinaex123.mob_jar.init.MJBlockEntities;
import com.chinaex123.mob_jar.init.MJEntities;
import com.chinaex123.mob_jar.init.MJItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = MobJar.MODID, value = Dist.CLIENT)
public final class MJClient {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MJBlockEntities.MOB_JAR.get(), MobJarRenderer::new);
        event.registerEntityRenderer(MJEntities.THROWN_CREEPER_JAR.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(MJEntities.THROWN_TNT.get(), ThrownTntRenderer::new);
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(VariantOverrides.LISTENER);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return MobJarItemRenderer.instance();
            }
        }, MJItems.MOB_JAR.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return MobJarItemRenderer.instance();
            }
        }, MJItems.MOB_GROWTH_JAR.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return MobJarItemRenderer.instance();
            }
        }, MJItems.MOB_CONVERSION_JAR.get());
    }
}
