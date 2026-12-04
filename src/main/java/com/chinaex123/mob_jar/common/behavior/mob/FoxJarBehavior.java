package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 狐狸罐
 * <p>
 * 可储存一件过滤物品，并将其叼在嘴里，
 * 随后缓慢地把与该过滤物品相匹配的掉落物收集进一个容器中。
 * 在叼运途中，食物类物品可能会丢失。
 */
public final class FoxJarBehavior implements MobJarBehavior {

    public static final String FILTER_KEY = "fox_filter";

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.FOX_ENABLED.get() || stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        if (stack.is(MJItemTags.CDR_FOX)) {
            return upgradeRange(context, stack, player);
        }

        ItemStack previous = context.jar().getBehaviorItem(FILTER_KEY);
        if (!previous.isEmpty()) {
            Block.popResource(context.level(), context.pos(), previous.copy());
        }
        context.jar().setBehaviorItem(FILTER_KEY, stack);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.ITEM_FRAME_ADD_ITEM,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    private ItemInteractionResult upgradeRange(MobJarContext context, ItemStack stack,
            Player player) {
        StoredMob mob = context.mob();
        int steps = MobData.foxRangeSteps(mob);
        if (steps >= MobData.FOX_RANGE_MAX_STEPS) {
            player.displayClientMessage(
                    Component.translatable("message.mob_jar.fox_range_max"), true);
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob upgraded = MobData.withFoxRangeSteps(mob, steps + 1);
        context.jar().setStoredMob(upgraded);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        int diameter = MobData.foxRangeDiameter(upgraded);
        player.displayClientMessage(Component.translatable(
                "message.mob_jar.fox_range_expanded", diameter, diameter, diameter), true);
        context.level().playSound(null, context.pos(), SoundEvents.FOX_SCREECH,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        ItemStack filter = context.jar().getBehaviorItem(FILTER_KEY);
        if (filter.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (context.isServerSide()) {
            Block.popResource(context.level(), context.pos(), filter.copy());
            context.jar().setBehaviorItem(FILTER_KEY, ItemStack.EMPTY);
            context.level().playSound(null, context.pos(), SoundEvents.ITEM_FRAME_REMOVE_ITEM,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.FOX_ENABLED.get()) {
            return;
        }

        ItemStack filter = context.jar().getBehaviorItem(FILTER_KEY);
        int interval = MJServerConfig.FOX_COLLECT_INTERVAL_TICKS.get();
        if (filter.isEmpty() || context.level().getGameTime() % interval != 0L) {
            return;
        }

        Direction direction = MJServerConfig.FOX_DIRECTION.get();
        BlockPos targetPos = context.pos().relative(direction);
        IItemHandler target = context.level().getCapability(Capabilities.ItemHandler.BLOCK,
                targetPos, direction.getOpposite());
        if (target == null) {
            return;
        }

        double radius = MobData.foxRangeRadius(context.mob());
        AABB area = new AABB(context.pos()).inflate(radius);
        List<ItemEntity> items = context.level().getEntitiesOfClass(ItemEntity.class, area,
                item -> item.isAlive() && !item.getItem().isEmpty()
                        && ItemStack.isSameItem(item.getItem(), filter));

        for (ItemEntity item : items) {
            ItemStack original = item.getItem();
            if (original.has(DataComponents.FOOD)
                    && context.level().random.nextFloat()
                            < MJServerConfig.FOX_FOOD_DROP_CHANCE.get().floatValue()) {
                original.shrink(1);
                if (original.isEmpty()) {
                    item.discard();
                    continue;
                }
                item.setItem(original);
            }

            ItemStack remainder = ItemHandlerHelper.insertItem(target, original, false);
            if (remainder.getCount() == original.getCount()) {
                continue;
            }
            if (remainder.isEmpty()) {
                item.discard();
            } else {
                item.setItem(remainder);
            }
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.FOX_ENABLED.get()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        int diameter = MobData.foxRangeDiameter(context.mob());
        lines.add(Component.translatable("tooltip.mob_jar.jade.fox_range",
                diameter, diameter, diameter));
        ItemStack filter = context.jar().getBehaviorItem(FILTER_KEY);
        if (!filter.isEmpty()) {
            lines.add(Component.translatable("tooltip.mob_jar.jade.fox_filter",
                    filter.getHoverName()));
        }
        return lines;
    }

    @Override
    public List<ItemStack> getExtraDrops(MobJarContext context) {
        ItemStack filter = context.jar().getBehaviorItem(FILTER_KEY);
        return filter.isEmpty() ? List.of() : List.of(filter.copy());
    }

    @Override
    public void applyDisplayState(MobJarContext context, Entity entity) {
        if (entity instanceof Fox fox) {
            fox.setItemInHand(InteractionHand.MAIN_HAND,
                    context.jar().getBehaviorItem(FILTER_KEY).copy());
        }
    }
}
