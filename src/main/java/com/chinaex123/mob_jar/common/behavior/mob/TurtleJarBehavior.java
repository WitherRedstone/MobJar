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
 * 海龟罐
 * <p>
 * 空手获取海龟鳞甲，10 分钟冷却；可喂食 CDR_TURTLE 缩短冷却。
 */
public final class TurtleJarBehavior implements MobJarBehavior {

    private static final int COOLDOWN_TICKS = 20 * 60 * 10;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.TURTLE_ENABLED.get() || !stack.is(MJItemTags.CDR_TURTLE)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_TURTLE,
                MJServerConfig.TURTLE_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.TURTLE_ENABLED.get()) {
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

        ItemStack scute = new ItemStack(Items.TURTLE_SCUTE);
        if (!player.getInventory().add(scute)) {
            player.drop(scute, false);
        }
        AbilityCooldowns.start(context, COOLDOWN_TICKS);
        AbilityCooldowns.playReadySound(context);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        return MJServerConfig.TURTLE_ENABLED.get() ? AbilityCooldowns.jade(context) : List.of();
    }
}
