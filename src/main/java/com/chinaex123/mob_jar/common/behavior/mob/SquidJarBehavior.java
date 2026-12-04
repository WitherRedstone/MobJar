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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * 鱿鱼和发光鱿鱼罐
 * <p>
 * 空手获取墨囊，5 分钟冷却；可喂食 CDR_SQUID 缩短冷却。
 */
public final class SquidJarBehavior implements MobJarBehavior {

    private static final int COOLDOWN_TICKS = 20 * 60 * 5;

    private final boolean glowSquid;

    public SquidJarBehavior(boolean glowSquid) {
        this.glowSquid = glowSquid;
    }

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.SQUID_ENABLED.get() || !stack.is(MJItemTags.CDR_SQUID)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_SQUID,
                MJServerConfig.SQUID_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.SQUID_ENABLED.get()) {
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

        ItemStack ink = new ItemStack(this.glowSquid ? Items.GLOW_INK_SAC : Items.INK_SAC);
        if (!player.getInventory().add(ink)) {
            player.drop(ink, false);
        }
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.SQUID_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
