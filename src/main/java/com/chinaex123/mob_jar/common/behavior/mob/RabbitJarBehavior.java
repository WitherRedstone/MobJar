package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 兔子罐
 * <p>
 * 1 分钟跳跃提升，5% 概率额外获得兔子脚，冷却 3 分钟。
 * 喂食 #mob_jar:cdr_rabbit 可以缩短剩余冷却。
 */
public final class RabbitJarBehavior implements MobJarBehavior {

    private static final int EFFECT_TICKS = 20 * 60;
    private static final int COOLDOWN_TICKS = 20 * 60 * 3;
    private static final float RABBIT_FOOT_CHANCE = 0.05F;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.RABBIT_ENABLED.get() || !stack.is(MJItemTags.CDR_RABBIT)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_RABBIT,
                MJServerConfig.RABBIT_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.RABBIT_ENABLED.get()) {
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

        player.addEffect(new MobEffectInstance(MobEffects.JUMP, EFFECT_TICKS, 0));
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);

        if (context.level().random.nextFloat() < RABBIT_FOOT_CHANCE) {
            ItemStack foot = new ItemStack(Items.RABBIT_FOOT);
            if (!player.getInventory().add(foot)) {
                player.drop(foot, false);
            }
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.rabbit_foot"), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.RABBIT_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
