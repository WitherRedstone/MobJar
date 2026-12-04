package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.common.trading.VillagerTrading;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * 流浪商人罐
 * <p>
 * 空手打开原版交易界面，装罐 10 分钟后逃走。
 */
public final class WanderingTraderJarBehavior implements MobJarBehavior {

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (context.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            return VillagerTrading.tryOpenWanderingTrader(context.serverLevel(), serverPlayer,
                    context.jar());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onEscape(MobJarContext context) {
        context.level().playSound(null, context.pos(), SoundEvents.WANDERING_TRADER_DISAPPEARED,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        if (context.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    context.pos().getX() + 0.5D, context.pos().getY() + 0.8D,
                    context.pos().getZ() + 0.5D, 12, 0.25D, 0.25D, 0.25D, 0.02D);
        }
        for (Player player : context.level().players()) {
            if (player.distanceToSqr(context.pos().getX() + 0.5D, context.pos().getY() + 0.5D,
                    context.pos().getZ() + 0.5D) <= 64.0D) {
                player.displayClientMessage(
                        Component.translatable("message.mob_jar.wandering_trader_escaped"), true);
            }
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        long remaining = MobData.remainingEscapeTicks(context.mob());
        if (remaining <= 0L) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.escape",
                MobData.formatTicks(remaining)));
    }
}
