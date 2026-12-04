package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 蜜蜂罐
 * <p>
 * 产出蜜脾/蜂蜜瓶，喂食蜂蜜或蜜脾后为周围农作物提供授粉加速。
 */
public final class BeeJarBehavior implements MobJarBehavior {

    private static final int HONEY_COOLDOWN_TICKS = 20 * 60 * 10;
    private static final long POLLINATION_TICK_STEP = 20L;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.BEE_ENABLED.get()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean glassBottle = stack.is(Items.GLASS_BOTTLE);
        boolean longFeed = stack.is(MJItemTags.FUNCTION_BEE_60S);
        boolean shortFeed = stack.is(MJItemTags.FUNCTION_BEE_30S);
        boolean cooldownFeed = stack.is(MJItemTags.CDR_BEE);
        boolean shears = stack.is(Items.SHEARS);
        if (!glassBottle && !longFeed && !shortFeed && !cooldownFeed && !shears) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ItemInteractionResult.SUCCESS;
        }
        if (context.mob().baby()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.bee_baby"), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (shears) {
            long remaining = MobData.beePollinationTicks(context.mob());
            if (remaining <= 0L) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.mob_jar.bee_pollination_inactive"), true);
                return ItemInteractionResult.SUCCESS;
            }

            context.jar().setStoredMob(MobData.withBeePollinationTicks(context.mob(), 0L));
            context.level().playSound(null, context.pos(), SoundEvents.SHEEP_SHEAR,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.bee_pollination_stopped"), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (longFeed || shortFeed) {
            feedPollination(context, stack, player, longFeed);
            return ItemInteractionResult.SUCCESS;
        }

        if (cooldownFeed) {
            AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_BEE,
                    MJServerConfig.BEE_FEED_REDUCTION.get());
            return ItemInteractionResult.SUCCESS;
        }

        produce(context, stack, player, Items.HONEY_BOTTLE, true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.BEE_ENABLED.get()) {
            return InteractionResult.PASS;
        }
        if (context.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (context.mob().baby()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.bee_baby"), true);
            return InteractionResult.SUCCESS;
        }

        produce(context, ItemStack.EMPTY, player, Items.HONEYCOMB, false);
        return InteractionResult.SUCCESS;
    }

    private static void produce(MobJarContext context, ItemStack tool, Player player,
                                net.minecraft.world.item.Item resultItem, boolean consumeBottle) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (AbilityCooldowns.isOnCooldown(context, serverPlayer)) {
            return;
        }

        ItemStack result = new ItemStack(resultItem);
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        if (consumeBottle && !player.getAbilities().instabuild) {
            tool.shrink(1);
        }

        AbilityCooldowns.start(context, HONEY_COOLDOWN_TICKS);
        context.level().playSound(null, context.pos(), SoundEvents.BEEHIVE_WORK,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void feedPollination(MobJarContext context, ItemStack stack,
                                        Player player, boolean longFeed) {
        long maxTicks = Math.max(1, MJServerConfig.BEE_POLLINATION_MAX_SECONDS.get()) * 20L;
        long current = MobData.beePollinationTicks(context.mob());
        if (current >= maxTicks) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.mob_jar.bee_pollination_max"), true);
            }
            return;
        }

        long added = longFeed ? 60L * 20L : 30L * 20L;
        long updated = Math.min(maxTicks, current + added);
        context.jar().setStoredMob(MobData.withBeePollinationTicks(context.mob(), updated));

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.GENERIC_EAT,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "message.mob_jar.bee_pollination_fed",
                    MobData.formatTicks(updated)), true);
        }
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.BEE_ENABLED.get()) {
            return;
        }

        long remaining = MobData.beePollinationTicks(context.mob());
        if (remaining <= 0L || context.level().getGameTime() % POLLINATION_TICK_STEP != 0L) {
            return;
        }

        long updated = Math.max(0L, remaining - POLLINATION_TICK_STEP);
        context.jar().setStoredMob(MobData.withBeePollinationTicks(context.mob(), updated));
        if (updated > 0L) {
            pollinate(context, updated);
        }
    }

    private static void pollinate(MobJarContext context, long remainingTicks) {
        int[] range = rangeFor(remainingTicks);
        int radiusXZ = range[0];
        int radiusY = range[1];
        BlockPos center = context.pos();
        ServerLevel level = context.serverLevel();

        BlockPos min = center.offset(-radiusXZ, -radiusY, -radiusXZ);
        BlockPos max = center.offset(radiusXZ, radiusY, radiusXZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (!isCrop(state) || !state.isRandomlyTicking()) {
                continue;
            }
            BlockPos immutablePos = pos.immutable();
            state.randomTick(level, immutablePos, level.random);
            if (level.getBlockState(immutablePos) != state) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        immutablePos.getX() + 0.5D,
                        immutablePos.getY() + 0.5D,
                        immutablePos.getZ() + 0.5D,
                        1, 0.25D, 0.25D, 0.25D, 0.0D);
            }
        }
    }

    private static boolean isCrop(BlockState state) {
        return state.is(BlockTags.CROPS)
                || state.getBlock() instanceof StemBlock
                || state.getBlock() instanceof NetherWartBlock
                || state.getBlock() instanceof SweetBerryBushBlock
                || state.getBlock() instanceof CocoaBlock;
    }

    private static int[] rangeFor(long remainingTicks) {
        if (remainingTicks >= 8L * 60L * 20L) {
            return new int[]{MJServerConfig.BEE_RANGE4_XZ.get(), MJServerConfig.BEE_RANGE4_Y.get()};
        }
        if (remainingTicks >= 5L * 60L * 20L) {
            return new int[]{MJServerConfig.BEE_RANGE3_XZ.get(), MJServerConfig.BEE_RANGE3_Y.get()};
        }
        if (remainingTicks >= 3L * 60L * 20L) {
            return new int[]{MJServerConfig.BEE_RANGE2_XZ.get(), MJServerConfig.BEE_RANGE2_Y.get()};
        }
        return new int[]{MJServerConfig.BEE_RANGE1_XZ.get(), MJServerConfig.BEE_RANGE1_Y.get()};
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.BEE_ENABLED.get()) {
            return List.of();
        }

        List<Component> lines = new ArrayList<>(AbilityCooldowns.jade(context));
        long remaining = MobData.beePollinationTicks(context.mob());
        if (remaining > 0L) {
            int[] range = rangeFor(remaining);
            int x = range[0] * 2 + 1;
            int y = range[1] * 2 + 1;
            lines.add(Component.translatable("tooltip.mob_jar.jade.bee_mode"));
            lines.add(Component.translatable("tooltip.mob_jar.jade.bee_range", x, y, x));
            lines.add(Component.translatable("tooltip.mob_jar.jade.bee_time",
                    MobData.formatTicks(remaining)));
        }
        return lines;
    }
}
