package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 河豚罐
 * <p>
 * 放置后每 20 tick 对半径 3 格范围内的生物施加中毒。
 */
public final class PufferfishJarBehavior implements MobJarBehavior {

    private static final int POISON_INTERVAL = 20;
    private static final int POISON_DURATION_TICKS = 20 * 5;

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.PUFFERFISH_ENABLED.get()
                || context.level().getGameTime() % POISON_INTERVAL != 0L) {
            return;
        }

        AABB area = new AABB(context.pos()).inflate(3.0D);
        for (LivingEntity entity : context.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !(entity instanceof Player player && player.isSpectator()))) {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, POISON_DURATION_TICKS, 0));
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.PUFFERFISH_ENABLED.get()
                ? List.of(Component.translatable("tooltip.mob_jar.jade.pufferfish_aura"))
                : List.of();
    }
}
