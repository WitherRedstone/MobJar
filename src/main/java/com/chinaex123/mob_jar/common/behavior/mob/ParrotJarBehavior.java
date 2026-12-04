package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * 鹦鹉罐
 * <p>
 * 放置后周期探测周围的敌对生物，产生粒子和提示；
 * 使用 CDR_PARROT 物品可以扩大探测范围。
 */
public final class ParrotJarBehavior implements MobJarBehavior {

    private static final int SCAN_INTERVAL = 40;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.PARROT_ENABLED.get() || !stack.is(MJItemTags.CDR_PARROT)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        int steps = MobData.parrotRangeSteps(context.mob());
        if (steps >= MobData.PARROT_RANGE_MAX_STEPS) {
            player.displayClientMessage(
                    Component.translatable("message.mob_jar.parrot_range_max"), true);
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob upgraded = MobData.withParrotRangeSteps(context.mob(), steps + 1);
        context.jar().setStoredMob(upgraded);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        int diameter = MobData.parrotRangeDiameter(upgraded);
        player.displayClientMessage(Component.translatable(
                "message.mob_jar.parrot_range_expanded", diameter, diameter, diameter), true);
        context.level().playSound(null, context.pos(), SoundEvents.PARROT_AMBIENT,
                SoundSource.BLOCKS, 1.0F, 1.2F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.PARROT_ENABLED.get()
                || context.level().getGameTime() % SCAN_INTERVAL != 0L) {
            return;
        }

        AABB area = new AABB(context.pos()).inflate(MobData.parrotRangeRadius(context.mob()));
        List<LivingEntity> hostiles = context.level().getEntitiesOfClass(
                LivingEntity.class, area,
                entity -> entity.isAlive() && !entity.isSpectator()
                        && (entity instanceof Enemy
                        || entity.getType().getCategory() == MobCategory.MONSTER));
        if (hostiles.isEmpty()) {
            return;
        }

        ServerLevel level = context.serverLevel();
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                context.pos().getX() + 0.5D, context.pos().getY() + 0.8D,
                context.pos().getZ() + 0.5D, 2, 0.15D, 0.15D, 0.15D, 0.0D);

        Component message = Component.translatable(
                "message.mob_jar.parrot_hostiles", hostiles.size());
        for (Player nearby : level.players()) {
            if (nearby instanceof ServerPlayer serverPlayer
                    && serverPlayer.distanceToSqr(context.pos().getX() + 0.5D,
                    context.pos().getY() + 0.5D, context.pos().getZ() + 0.5D) <= 64.0D * 64.0D) {
                serverPlayer.displayClientMessage(message, true);
            }
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.PARROT_ENABLED.get()) {
            return List.of();
        }
        int diameter = MobData.parrotRangeDiameter(context.mob());
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.mob_jar.jade.parrot_range",
                diameter, diameter, diameter));
        return lines;
    }
}
