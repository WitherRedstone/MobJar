package com.chinaex123.mob_jar.common.behavior.mob;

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
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ItemAbilities;

import java.util.List;

/**
 * 犰狳罐
 * <p>
 * 刷子取鳞甲，喂食缩短冷却。
 */
public final class ArmadilloJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.ARMADILLO_ENABLED.get()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean brushing = stack.canPerformAction(ItemAbilities.BRUSH_BRUSH);
        boolean feeding = stack.is(MJItemTags.CDR_ARMADILLO);
        if (!brushing && !feeding) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ItemInteractionResult.SUCCESS;
        }

        long now = context.level().getGameTime();
        long remaining = MobData.remainingArmadilloCooldown(context.mob(), now);

        if (brushing) {
            if (context.mob().baby()) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.mob_jar.armadillo_baby"), true);
                return ItemInteractionResult.SUCCESS;
            }
            if (remaining > 0L) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.mob_jar.armadillo_cooldown",
                                MobData.formatTicks(remaining)), true);
                return ItemInteractionResult.SUCCESS;
            }

            ItemStack scute = new ItemStack(Items.ARMADILLO_SCUTE);
            if (!player.getInventory().add(scute)) {
                player.drop(scute, false);
            }
            stack.hurtAndBreak(1, player,
                    hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

            long cooldownTicks = MJServerConfig.ARMADILLO_COOLDOWN_SECONDS.get() * 20L;
            context.jar().setStoredMob(MobData.withArmadilloCooldown(context.mob(), now + cooldownTicks));
            context.level().playSound(null, context.pos(), SoundEvents.ARMADILLO_BRUSH,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            return ItemInteractionResult.SUCCESS;
        }

        if (remaining <= 0L) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.armadillo_no_cooldown"), true);
            return ItemInteractionResult.SUCCESS;
        }
        long floor = MobData.cooldownReductionFloorTicks();
        if (remaining <= floor) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.cooldown_too_short",
                            MobData.formatTicks(floor)), true);
            return ItemInteractionResult.SUCCESS;
        }

        context.jar().setStoredMob(MobData.reduceArmadilloCooldown(context.mob(), now,
                MJServerConfig.ARMADILLO_FEED_REDUCTION.get()));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.GENERIC_EAT,
                SoundSource.BLOCKS, 1.0F, 1.0F);

        int percent = (int) Math.round(MJServerConfig.ARMADILLO_FEED_REDUCTION.get() * 100.0D);
        serverPlayer.displayClientMessage(
                Component.translatable("message.mob_jar.armadillo_fed", percent), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        long remaining = MobData.remainingArmadilloCooldown(context.mob(),
                context.level().getGameTime());
        if (remaining <= 0L) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.armadillo_cooldown",
                MobData.formatTicks(remaining)));
    }
}
