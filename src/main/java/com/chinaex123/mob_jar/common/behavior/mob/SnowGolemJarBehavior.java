package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.init.MJBlockTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * 雪傀儡罐
 * <p>
 * 空手右键获得 1-2 个雪球，冷却 3 分钟。
 * 放在 #mob_jar:snow_golem_attack_target 方块上时，
 * 每 40 tick 向周围 10 格内最近的敌对生物投掷雪球。
 */
public final class SnowGolemJarBehavior implements MobJarBehavior {

    private static final int COOLDOWN_TICKS = 20 * 60 * 3;
    private static final int ATTACK_INTERVAL_TICKS = 40;
    private static final double ATTACK_RANGE = 10.0D;

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.SNOW_GOLEM_ENABLED.get()) {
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

        int count = 1 + context.level().random.nextInt(2);
        ItemStack snowballs = new ItemStack(Items.SNOWBALL, count);
        if (!player.getInventory().add(snowballs)) {
            player.drop(snowballs, false);
        }
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.SNOW_GOLEM_ENABLED.get()) {
            return;
        }
        if (context.level().getGameTime() % ATTACK_INTERVAL_TICKS != 0) {
            return;
        }
        if (!context.level().getBlockState(context.pos().below()).is(MJBlockTags.SNOW_GOLEM_ATTACK_TARGET)) {
            return;
        }

        Vec3 center = Vec3.atCenterOf(context.pos());
        AABB area = new AABB(context.pos()).inflate(ATTACK_RANGE);
        LivingEntity target = context.level().getEntitiesOfClass(LivingEntity.class, area,
                        entity -> entity instanceof Enemy && entity.isAlive() && !entity.isSpectator())
                .stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center)))
                .orElse(null);
        if (target == null) {
            return;
        }

        double spawnX = center.x;
        double spawnY = context.pos().getY() + 0.8D;
        double spawnZ = center.z;
        Snowball snowball = new Snowball(context.level(), spawnX, spawnY, spawnZ);
        snowball.setItem(new ItemStack(Items.SNOWBALL));
        snowball.shoot(target.getX() - spawnX, target.getEyeY() - spawnY, target.getZ() - spawnZ,
                1.6F, 8.0F);
        context.level().addFreshEntity(snowball);
        context.level().playSound(null, context.pos(), SoundEvents.SNOW_GOLEM_SHOOT,
                SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.SNOW_GOLEM_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
