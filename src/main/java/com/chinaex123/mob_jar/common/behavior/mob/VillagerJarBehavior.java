package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.common.trading.VillagerTrading;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Optional;

/**
 * 村民罐
 * <p>
 * 安装/取下工作方块，空手打开交易界面。
 */
public final class VillagerJarBehavior implements MobJarBehavior {

    public static final String WORKSTATION_KEY = "workstation";

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        Optional<VillagerProfession> profession =
                VillagerTrading.professionFor(blockItem.getBlock().defaultBlockState());
        if (profession.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!VillagerTrading.canStoreWorkstation(context.mob(), context.level(), profession.get())) {
            if (VillagerTrading.isLocked(context.mob(), context.level())) {
                serverPlayer.displayClientMessage(Component.translatable("message.mob_jar.villager_locked"), true);
            } else {
                serverPlayer.displayClientMessage(Component.translatable("message.mob_jar.villager_cannot_change"), true);
            }
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob updated = VillagerTrading.installWorkstation(context.serverLevel(), context.jar(),
                profession.get());
        if (updated == null) {
            serverPlayer.displayClientMessage(Component.translatable("message.mob_jar.villager_locked"), true);
            return ItemInteractionResult.SUCCESS;
        }

        ItemStack old = context.jar().getBehaviorItem(WORKSTATION_KEY);
        context.jar().setStoredMob(updated);
        context.jar().setBehaviorItem(WORKSTATION_KEY, stack);
        if (!old.isEmpty()) {
            Block.popResource(context.level(), context.pos(), old.copy());
        }

        context.level().playSound(null, context.pos(), SoundEvents.ITEM_FRAME_ADD_ITEM,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            ItemStack station = context.jar().getBehaviorItem(WORKSTATION_KEY);
            if (station.isEmpty()) {
                return InteractionResult.PASS;
            }
            if (context.isServerSide()) {
                if (context.level() instanceof ServerLevel serverLevel) {
                    VillagerTrading.clearProfessionIfUnlocked(serverLevel, context.jar());
                }
                Block.popResource(context.level(), context.pos(), station.copy());
                context.jar().setBehaviorItem(WORKSTATION_KEY, ItemStack.EMPTY);
                context.level().playSound(null, context.pos(), SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }

        ItemStack station = context.jar().getBehaviorItem(WORKSTATION_KEY);
        if (station.isEmpty()) {
            if (context.isServerSide()) {
                player.displayClientMessage(
                        Component.translatable("message.mob_jar.villager_no_workstation"), true);
            }
            return InteractionResult.SUCCESS;
        }

        if (context.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            return VillagerTrading.tryOpenWithWorkstation(context.serverLevel(), serverPlayer,
                    context.jar(), station);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        ItemStack station = context.jar().getBehaviorItem(WORKSTATION_KEY);
        if (station.isEmpty()) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.workstation",
                station.getHoverName()));
    }

    @Override
    public List<ItemStack> getExtraDrops(MobJarContext context) {
        ItemStack station = context.jar().getBehaviorItem(WORKSTATION_KEY);
        if (station.isEmpty() || !MJServerConfig.DROP_WORKSTATION_ON_BREAK.get()) {
            return List.of();
        }
        return List.of(station.copy());
    }

    @Override
    public ItemStack getDisplayItem(MobJarContext context) {
        return context.jar().getBehaviorItem(WORKSTATION_KEY);
    }
}
