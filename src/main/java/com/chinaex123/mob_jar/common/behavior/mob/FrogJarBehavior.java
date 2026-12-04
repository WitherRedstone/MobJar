package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;

/**
 * 青蛙罐
 * <p>
 * 会吃掉小型岩浆怪（得到蛙明灯）或小型史莱姆（得到黏液球），
 * 并把产物存入附近的容器中。
 */
public final class FrogJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.FROG_ENABLED.get() || !stack.is(MJItemTags.CDR_FROG)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob mob = context.mob();
        int steps = MobData.frogRangeSteps(mob);
        if (steps >= MobData.FROG_RANGE_MAX_STEPS) {
            player.displayClientMessage(
                    Component.translatable("message.mob_jar.frog_range_max"), true);
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob upgraded = MobData.withFrogRangeSteps(mob, steps + 1);
        context.jar().setStoredMob(upgraded);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        int diameter = MobData.frogRangeDiameter(upgraded);
        player.displayClientMessage(Component.translatable(
                "message.mob_jar.frog_range_expanded", diameter, diameter, diameter), true);
        context.level().playSound(null, context.pos(), SoundEvents.FROG_AMBIENT,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.FROG_ENABLED.get()) {
            return;
        }
        int interval = MJServerConfig.FROG_COLLECT_INTERVAL_TICKS.get();
        if (context.level().getGameTime() % interval != 0L) {
            return;
        }

        double radius = MobData.frogRangeRadius(context.mob());
        AABB area = new AABB(context.pos()).inflate(radius);
        List<LivingEntity> food = context.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive()
                        && (entity instanceof MagmaCube cube && cube.getSize() == 1
                        || entity instanceof Slime slime && slime.getSize() == 1));
        if (food.isEmpty()) {
            return;
        }

        LivingEntity prey = food.get(context.level().random.nextInt(food.size()));
        boolean magma = prey instanceof MagmaCube;
        ItemStack result = new ItemStack(magma ? froglight(context.mob()) : Items.SLIME_BALL);
        prey.discard();
        deposit(context, result);
        context.level().playSound(null, context.pos(), SoundEvents.FROG_EAT,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private net.minecraft.world.item.Item froglight(StoredMob mob) {
        String variant = mob.entityData().getString("variant");
        if (variant.endsWith("warm")) {
            return Items.PEARLESCENT_FROGLIGHT;
        }
        if (variant.endsWith("cold")) {
            return Items.VERDANT_FROGLIGHT;
        }
        return Items.OCHRE_FROGLIGHT;
    }

    private void deposit(MobJarContext context, ItemStack stack) {
        Direction direction = MJServerConfig.FROG_DIRECTION.get();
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

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.FROG_ENABLED.get()) {
            return List.of();
        }
        int diameter = MobData.frogRangeDiameter(context.mob());
        return List.of(Component.translatable("tooltip.mob_jar.jade.frog_range",
                diameter, diameter, diameter));
    }
}
