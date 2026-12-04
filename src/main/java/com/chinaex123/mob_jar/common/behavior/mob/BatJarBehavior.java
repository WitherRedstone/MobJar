package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * 蝙蝠罐
 * <p>
 * 空手右键获得 1 分钟夜视，冷却 3 分钟。
 */
public final class BatJarBehavior implements MobJarBehavior {

    private static final int EFFECT_TICKS = 20 * 60;
    private static final int COOLDOWN_TICKS = 20 * 60 * 3;

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.BAT_ENABLED.get()) {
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

        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_TICKS, 0));
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.BAT_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
