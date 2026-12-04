package com.chinaex123.mob_jar.common.behavior;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public final class AvoidCatJarGoal extends Goal {

    public static final String FEAR_UNTIL_TAG = "MobJarCatFearUntil";
    private static final long FEAR_TICKS = 20L * 10L;
    private static final double WALK_SPEED = 1.0D;
    private static final double SPRINT_SPEED = 1.2D;

    private final PathfinderMob mob;
    @Nullable
    private BlockPos jarPos;
    @Nullable
    private Path path;
    private int nextScanTick;

    public AvoidCatJarGoal(PathfinderMob mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!MJServerConfig.CAT_ENABLED.get()) {
            return false;
        }
        if (this.mob.tickCount < this.nextScanTick) {
            return false;
        }
        this.nextScanTick = this.mob.tickCount + 10;

        this.jarPos = findNearestCatJar();
        if (this.jarPos == null) {
            return false;
        }

        Vec3 jarCenter = Vec3.atCenterOf(this.jarPos);
        Vec3 retreatDirection = getRetreatDirection(jarCenter);
        this.path = findRetreatPath(jarCenter, retreatDirection);
        return this.path != null;
    }

    private Vec3 getRetreatDirection(Vec3 jarCenter) {
        Vec3 towardJar = new Vec3(
                jarCenter.x - this.mob.getX(), 0.0D, jarCenter.z - this.mob.getZ());
        if (towardJar.lengthSqr() < 1.0E-4D) {
            return new Vec3(1.0D, 0.0D, 0.0D);
        }
        towardJar = towardJar.normalize();

        Vec3 motion = this.mob.getDeltaMovement();
        Vec3 horizontalMotion = new Vec3(motion.x, 0.0D, motion.z);
        if (horizontalMotion.lengthSqr() > 1.0E-4D) {
            Vec3 motionDirection = horizontalMotion.normalize();
            if (motionDirection.dot(towardJar) > 0.1D) {
                // 正在朝罐子走：原路返回。
                return motionDirection.scale(-1.0D);
            }
        }
        // 静止或已经在往外走：沿罐子指向苦力怕的方向继续退。
        return towardJar.scale(-1.0D);
    }

    @Nullable
    private Path findRetreatPath(Vec3 jarCenter, Vec3 retreatDirection) {
        double currentDistance = jarCenter.distanceToSqr(this.mob.position());
        for (double distance : new double[]{16.0D, 12.0D, 8.0D, 4.0D}) {
            Vec3 target = this.mob.position().add(retreatDirection.scale(distance));
            if (jarCenter.distanceToSqr(target) <= currentDistance) {
                continue;
            }
            Path candidate = this.mob.getNavigation().createPath(
                    target.x, this.mob.getY(), target.z, 0);
            if (candidate != null) {
                return candidate;
            }
        }
        return null;
    }

    @Nullable
    private BlockPos findNearestCatJar() {
        int rangeXZ = MJServerConfig.CAT_SCARE_RANGE_XZ.get();
        int rangeY = MJServerConfig.CAT_SCARE_RANGE_Y.get();
        BlockPos center = this.mob.blockPosition();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-rangeXZ, -rangeY, -rangeXZ),
                center.offset(rangeXZ, rangeY, rangeXZ))) {
            if (!(this.mob.level().getBlockEntity(pos) instanceof MobJarBlockEntity jar)) {
                continue;
            }
            StoredMob storedMob = jar.getStoredMob();
            if (!MobData.isCat(storedMob) && !MobData.isOcelot(storedMob)) {
                continue;
            }

            double distance = pos.distSqr(center);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = pos.immutable();
            }
        }
        return nearest;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.mob.setTarget(null);
        this.mob.setLastHurtByMob(null);
        this.mob.getPersistentData().putLong(FEAR_UNTIL_TAG, this.mob.level().getGameTime() + FEAR_TICKS);
        this.mob.getNavigation().moveTo(this.path, WALK_SPEED);
    }

    @Override
    public void stop() {
        this.jarPos = null;
        this.path = null;
    }

    @Override
    public void tick() {
        if (this.jarPos == null) {
            return;
        }
        double distance = this.mob.distanceToSqr(Vec3.atCenterOf(this.jarPos));
        this.mob.getNavigation().setSpeedModifier(distance < 49.0D ? SPRINT_SPEED : WALK_SPEED);
    }
}
