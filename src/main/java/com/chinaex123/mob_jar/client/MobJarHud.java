package com.chinaex123.mob_jar.client;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.item.MobJarItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = MobJar.MODID, value = Dist.CLIENT)
public final class MobJarHud {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !player.isUsingItem()) {
            return;
        }
        ItemStack stack = player.getUseItem();
        if (!(stack.getItem() instanceof MobJarItem) || !MobJarItem.isChargeableThrowable(stack)) {
            return;
        }
        float progress = MobJarItem.getChargeProgress(stack, player);
        progress = Math.clamp(progress, 0.0F, 1.0F);

        GuiGraphics graphics = event.getGuiGraphics();
        int width = 40;
        int x = (graphics.guiWidth() - width) / 2;
        int y = graphics.guiHeight() / 2 + 18;
        graphics.fill(x, y, x + width, y + 4, 0xA0000000);
        graphics.fill(x + 1, y + 1, x + 1 + (int) ((width - 2) * progress), y + 3, 0xFFFFC64D);
    }
}
