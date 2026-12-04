package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 烈焰人罐
 * <p>
 * 当被放置在已点燃的熔炉下方时，
 * 会消耗其中储存的可燃时间，使熔炉额外推进一次刻（tick）。
 * 向罐中投入可燃物，即可增加其可燃时间。
 */
public final class BlazeJarBehavior implements MobJarBehavior {

    private static final int TICK_STEP = 20;

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.BLAZE_ENABLED.get() || player == null || stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int burnTicks = stack.getBurnTime(RecipeType.SMELTING);
        if (burnTicks <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        long maxTicks = Math.max(1L, MJServerConfig.BLAZE_MAX_SECONDS.get()) * 20L;
        long current = MobData.blazeFuelTicks(context.mob());
        if (current >= maxTicks) {
            player.displayClientMessage(
                    Component.translatable("message.mob_jar.blaze_fuel_max"), true);
            return ItemInteractionResult.SUCCESS;
        }
        long added = Math.min(maxTicks - current, burnTicks);
        context.jar().setStoredMob(MobData.withBlazeFuelTicks(context.mob(), current + added));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.BLAZE_BURN,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.BLAZE_ENABLED.get()) {
            return;
        }
        long fuel = MobData.blazeFuelTicks(context.mob());
        if (fuel <= 0L) {
            return;
        }

        BlockPos furnacePos = context.pos().above();
        BlockState state = context.level().getBlockState(furnacePos);
        if (!state.hasProperty(BlockStateProperties.LIT) || !state.getValue(BlockStateProperties.LIT)
                || !(context.level().getBlockEntity(furnacePos) instanceof AbstractFurnaceBlockEntity furnace)) {
            return;
        }

        // Give the furnace one additional server tick: twice the smelting/fuel speed.
        AbstractFurnaceBlockEntity.serverTick(context.level(), furnacePos, state, furnace);

        if (context.level().getGameTime() % TICK_STEP == 0L) {
            context.jar().setStoredMob(MobData.withBlazeFuelTicks(context.mob(),
                    Math.max(0L, fuel - TICK_STEP)));
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.BLAZE_ENABLED.get()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.mob_jar.jade.blaze_mode"));
        long fuel = MobData.blazeFuelTicks(context.mob());
        if (fuel > 0L) {
            lines.add(Component.translatable("tooltip.mob_jar.jade.blaze_time",
                    MobData.formatTicks(fuel)));
        }
        return lines;
    }
}
