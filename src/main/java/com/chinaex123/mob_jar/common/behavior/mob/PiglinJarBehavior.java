package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;

/**
 * 猪灵罐
 * <p>
 * 金制物品会依照原版猪灵的以物易物战利品表完成以物易物。
 * 产物优先输出到配置指定的容器方向，
 * 若该方向没有可用容器，则退回为在罐子处掉落。
 */
public final class PiglinJarBehavior implements MobJarBehavior {

    private static final int BARTER_DELAY_TICKS = 119;
    private static final String ITEM_KEY = "piglin_barter_item";

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.PIGLIN_ENABLED.get() || stack.isEmpty()
                || !stack.is(ItemTags.PIGLIN_LOVED)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player == null) {
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob mob = context.mob();
        int count = MobData.piglinBarterCount(mob);
        long ticks = MobData.piglinBarterTicks(mob);
        context.jar().setStoredMob(MobData.withPiglinBarter(mob, ticks + BARTER_DELAY_TICKS, count + 1));
        context.jar().setBehaviorItem(ITEM_KEY, stack.copyWithCount(1));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.PIGLIN_ADMIRING_ITEM,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.PIGLIN_ENABLED.get()) {
            return;
        }
        long ticks = MobData.piglinBarterTicks(context.mob());
        if (ticks <= 0L) {
            return;
        }
        if (context.level().getGameTime() % 20L != 0L) {
            return;
        }

        long left = ticks - 20L;
        int count = MobData.piglinBarterCount(context.mob());
        if (left > 0L) {
            context.jar().setStoredMob(MobData.withPiglinBarter(context.mob(), left, count));
            return;
        }

        int remaining = Math.max(0, count - 1);
        context.jar().setStoredMob(MobData.withPiglinBarter(context.mob(),
                remaining > 0 ? BARTER_DELAY_TICKS : 0L, remaining));
        if (remaining == 0) {
            context.jar().setBehaviorItem(ITEM_KEY, ItemStack.EMPTY);
        }
        giveBarterLoot(context);
    }

    @Override
    public void applyDisplayState(MobJarContext context, Entity entity) {
        if (entity instanceof Piglin piglin) {
            piglin.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            piglin.setItemInHand(InteractionHand.OFF_HAND,
                    context.jar().getBehaviorItem(ITEM_KEY));
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.PIGLIN_ENABLED.get()) {
            return List.of();
        }
        long ticks = MobData.piglinBarterTicks(context.mob());
        if (ticks <= 0L) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.piglin_barter",
                MobData.formatTicks(ticks)));
    }

    private void giveBarterLoot(MobJarContext context) {
        if (!(context.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity piglin = MobData.createEntity(context.mob(), serverLevel);
        if (piglin == null) {
            return;
        }
        piglin.moveTo(context.pos().getX() + 0.5D, context.pos().getY() + 0.5D,
                context.pos().getZ() + 0.5D);
        LootTable table = serverLevel.getServer().reloadableRegistries()
                .getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
        for (ItemStack loot : table.getRandomItems(new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.THIS_ENTITY, piglin)
                .create(LootContextParamSets.PIGLIN_BARTER))) {
            if (!loot.isEmpty()) {
                deposit(context, loot);
            }
        }
    }

    private void deposit(MobJarContext context, ItemStack stack) {
        Direction direction = MJServerConfig.PIGLIN_DIRECTION.get();
        BlockPos targetPos = context.pos().relative(direction);
        IItemHandler target = context.level().getCapability(Capabilities.ItemHandler.BLOCK,
                targetPos, direction.getOpposite());
        if (target == null) {
            Block.popResource(context.level(), context.pos(), stack);
            return;
        }
        ItemStack remainder = ItemHandlerHelper.insertItem(target, stack, false);
        if (!remainder.isEmpty()) {
            Block.popResource(context.level(), context.pos(), remainder);
        }
    }
}
