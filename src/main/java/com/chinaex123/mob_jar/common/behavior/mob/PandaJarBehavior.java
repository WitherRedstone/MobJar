package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 熊猫罐
 * <p>
 * 只有体弱变种可以产出粘液球。
 */
public final class PandaJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.PANDA_ENABLED.get() || !stack.is(MJItemTags.CDR_PANDA)
                || !MobData.isWeakPanda(context.mob())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_PANDA,
                MJServerConfig.PANDA_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.PANDA_ENABLED.get()) {
            return InteractionResult.PASS;
        }
        if (!MobData.isWeakPanda(context.mob())) {
            if (context.isServerSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.mob_jar.panda_not_weak"), true);
            }
            return InteractionResult.SUCCESS;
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

        ItemStack result = new ItemStack(Items.SLIME_BALL);
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        AbilityCooldowns.start(context, MJServerConfig.PANDA_COOLDOWN_SECONDS.get() * 20);
        context.level().playSound(null, context.pos(), SoundEvents.ITEM_PICKUP,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.PANDA_ENABLED.get() || !MobData.isWeakPanda(context.mob())) {
            return List.of();
        }
        return AbilityCooldowns.jade(context);
    }
}
