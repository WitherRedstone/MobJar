package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 鸡罐
 * <p>
 * 空手拿鸡蛋，刷子拿羽毛，共用冷却。
 */
public final class ChickenJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.CHICKEN_ENABLED.get()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (stack.is(MJItemTags.CDR_CHICKEN)) {
            if (context.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_CHICKEN,
                    MJServerConfig.CHICKEN_FEED_REDUCTION.get());
            return ItemInteractionResult.SUCCESS;
        }

        if (!stack.is(Items.BRUSH)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ItemInteractionResult.SUCCESS;
        }
        if (AbilityCooldowns.isOnCooldown(context, serverPlayer)) {
            return ItemInteractionResult.SUCCESS;
        }

        give(context, player, Items.FEATHER);
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, player, slot);
        AbilityCooldowns.start(context, MJServerConfig.CHICKEN_COOLDOWN_SECONDS.get() * 20);
        context.level().playSound(null, context.pos(), SoundEvents.ITEM_PICKUP,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.CHICKEN_ENABLED.get()) {
            return InteractionResult.PASS;
        }
        if (context.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (AbilityCooldowns.isOnCooldown(context, serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        give(context, player, Items.EGG);
        AbilityCooldowns.start(context, MJServerConfig.CHICKEN_COOLDOWN_SECONDS.get() * 20);
        context.level().playSound(null, context.pos(), SoundEvents.ITEM_PICKUP,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static void give(MobJarContext context, Player player, Item item) {
        ItemStack result = new ItemStack(item);
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.CHICKEN_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
