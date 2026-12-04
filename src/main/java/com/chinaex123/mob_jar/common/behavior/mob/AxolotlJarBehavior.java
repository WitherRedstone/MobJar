package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.block.MobJarBlock;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 美西螈罐
 * <p>
 * 空手右键获得 1 分钟水下呼吸，冷却 5 分钟。
 * 喂食 #mob_jar:cdr_axolotl 可以缩短剩余冷却。
 * 放在水中时，每秒清除周围 5x5x5 生物的挖掘疲劳，
 * 并有 25% 概率给予 5 秒生命恢复 I。
 */
public final class AxolotlJarBehavior implements MobJarBehavior {

    private static final int EFFECT_TICKS = 20 * 60;
    private static final int COOLDOWN_TICKS = 20 * 60 * 5;
    private static final int AURA_INTERVAL_TICKS = 20;
    private static final double AURA_RADIUS = 2.0D;
    private static final float REGENERATION_CHANCE = 0.25F;
    private static final int REGENERATION_TICKS = 20 * 5;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.AXOLOTL_ENABLED.get() || !stack.is(MJItemTags.CDR_AXOLOTL)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_AXOLOTL,
                MJServerConfig.AXOLOTL_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.AXOLOTL_ENABLED.get()) {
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

        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, EFFECT_TICKS, 0));
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.AXOLOTL_ENABLED.get()) {
            return;
        }
        if (context.level().getGameTime() % AURA_INTERVAL_TICKS != 0) {
            return;
        }
        BlockState state = context.jar().getBlockState();
        if (!state.getOptionalValue(MobJarBlock.WATERLOGGED).orElse(false)) {
            return;
        }

        AABB area = new AABB(context.pos()).inflate(AURA_RADIUS);
        for (LivingEntity living : context.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !entity.isSpectator())) {
            living.removeEffect(MobEffects.DIG_SLOWDOWN);
            if (context.level().random.nextFloat() < REGENERATION_CHANCE) {
                living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_TICKS, 0));
            }
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.AXOLOTL_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
