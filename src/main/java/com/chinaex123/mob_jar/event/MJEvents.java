package com.chinaex123.mob_jar.event;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.block.MobJarBlock;
import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.common.behavior.AvoidCatJarGoal;
import com.chinaex123.mob_jar.common.behavior.AvoidWolfJarGoal;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.item.MobJarItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.BucketItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MobJar.MODID)
public final class MJEvents {

    @SubscribeEvent
    public static void onBucketUseOnJar(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof MobJarBlock
                && event.getItemStack().getItem() instanceof BucketItem) {
            event.setUseItem(TriState.FALSE);
            event.setUseBlock(TriState.TRUE);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (MobJarItem.tryCapture(event.getEntity(), event.getTarget(), event.getItemStack(), event.getHand())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof Creeper creeper) {
            boolean alreadyAdded = creeper.goalSelector.getAvailableGoals().stream()
                    .anyMatch(wrapped -> wrapped.getGoal() instanceof AvoidCatJarGoal);
            if (!alreadyAdded) {
                creeper.goalSelector.addGoal(3, new AvoidCatJarGoal(creeper));
            }
        }
        if (event.getEntity() instanceof AbstractSkeleton skeleton) {
            boolean alreadyAdded = skeleton.goalSelector.getAvailableGoals().stream()
                    .anyMatch(wrapped -> wrapped.getGoal() instanceof AvoidWolfJarGoal);
            if (!alreadyAdded) {
                skeleton.goalSelector.addGoal(3, new AvoidWolfJarGoal(skeleton));
            }
        }
    }

    @SubscribeEvent
    public static void onCreeperChangeTarget(LivingChangeTargetEvent event) {
        if (!MJServerConfig.CAT_ENABLED.get()
                || !(event.getEntity() instanceof Creeper creeper)
                || event.getNewAboutToBeSetTarget() == null
                || !(creeper.level() instanceof ServerLevel level)) {
            return;
        }
        long fearUntil = creeper.getPersistentData().getLong(AvoidCatJarGoal.FEAR_UNTIL_TAG);
        if (level.getGameTime() < fearUntil || hasCatJarNear(level, creeper.blockPosition())) {
            event.setCanceled(true);
        }
    }

    private static boolean hasCatJarNear(ServerLevel level, BlockPos center) {
        int rangeXZ = MJServerConfig.CAT_SCARE_RANGE_XZ.get();
        int rangeY = MJServerConfig.CAT_SCARE_RANGE_Y.get();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-rangeXZ, -rangeY, -rangeXZ),
                center.offset(rangeXZ, rangeY, rangeXZ))) {
            if (level.getBlockEntity(pos) instanceof MobJarBlockEntity jar) {
                StoredMob mob = jar.getStoredMob();
                if (MobData.isCat(mob) || MobData.isOcelot(mob)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onSkeletonChangeTarget(LivingChangeTargetEvent event) {
        if (!MJServerConfig.WOLF_ENABLED.get()
                || !(event.getEntity() instanceof AbstractSkeleton skeleton)
                || event.getNewAboutToBeSetTarget() == null
                || !(skeleton.level() instanceof ServerLevel level)) {
            return;
        }
        long fearUntil = skeleton.getPersistentData().getLong(AvoidWolfJarGoal.FEAR_UNTIL_TAG);
        if (level.getGameTime() < fearUntil || hasWolfJarNear(level, skeleton.blockPosition())) {
            event.setCanceled(true);
        }
    }

    private static boolean hasWolfJarNear(ServerLevel level, BlockPos center) {
        int rangeXZ = MJServerConfig.WOLF_SCARE_RANGE_XZ.get();
        int rangeY = MJServerConfig.WOLF_SCARE_RANGE_Y.get();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-rangeXZ, -rangeY, -rangeXZ),
                center.offset(rangeXZ, rangeY, rangeXZ))) {
            if (level.getBlockEntity(pos) instanceof MobJarBlockEntity jar
                    && MobData.isWolf(jar.getStoredMob())) {
                return true;
            }
        }
        return false;
    }
}
