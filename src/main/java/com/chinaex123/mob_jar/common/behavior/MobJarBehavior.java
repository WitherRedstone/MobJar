package com.chinaex123.mob_jar.common.behavior;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface MobJarBehavior {

    default ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    default boolean handlesBucketUse(ItemStack stack) {
        return false;
    }

    default InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        return InteractionResult.PASS;
    }

    default void serverTick(MobJarContext context) {
    }

    default void onEscape(MobJarContext context) {
    }

    default List<Component> getJadeLines(MobJarContext context) {
        return List.of();
    }

    default List<ItemStack> getExtraDrops(MobJarContext context) {
        return List.of();
    }

    default void applyDisplayState(MobJarContext context, Entity entity) {
    }

    default List<ItemStack> getOrbitItems(MobJarContext context) {
        return List.of();
    }

    default ItemStack getDisplayItem(MobJarContext context) {
        return ItemStack.EMPTY;
    }
}
