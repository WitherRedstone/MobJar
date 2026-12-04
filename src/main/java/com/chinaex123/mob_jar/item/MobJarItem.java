package com.chinaex123.mob_jar.item;

import com.chinaex123.mob_jar.common.entity.ThrownCreeperJar;
import com.chinaex123.mob_jar.common.entity.ThrownTnt;
import com.chinaex123.mob_jar.common.trading.VillagerTrading;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobConversionData;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJDataComponents;
import com.chinaex123.mob_jar.init.MJEntityTags;
import com.chinaex123.mob_jar.init.MJItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.List;

public class MobJarItem extends BlockItem {

    private static final int MAX_CHARGE_USE_TICKS = 72000;

    public MobJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static boolean isFilled(ItemStack stack) {
        return !getStoredMob(stack).isEmpty();
    }

    public static StoredMob getStoredMob(ItemStack stack) {
        StoredMob mob = stack.get(MJDataComponents.STORED_MOB.get());
        return mob == null || mob.isEmpty() ? StoredMob.EMPTY : mob;
    }

    public static FluidStack getFluid(ItemStack stack) {
        SimpleFluidContent content = stack.get(MJDataComponents.FLUID.get());
        return content == null || content.isEmpty() ? FluidStack.EMPTY : content.copy();
    }

    public static ItemStack withFluid(ItemStack stack, FluidStack fluid) {
        if (fluid == null || fluid.isEmpty()) {
            stack.remove(MJDataComponents.FLUID.get());
        } else {
            stack.set(MJDataComponents.FLUID.get(), SimpleFluidContent.copyOf(fluid));
        }
        return stack;
    }

    public static boolean hasWater(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        return !fluid.isEmpty() && fluid.is(FluidTags.WATER);
    }

    public static boolean isChargeableCreeper(ItemStack stack) {
        StoredMob mob = getStoredMob(stack);
        return MobData.isCreeper(mob) && !mob.baby();
    }

    public static boolean isChargeableTnt(ItemStack stack) {
        StoredMob mob = getStoredMob(stack);
        return MobData.isTnt(mob);
    }

    public static boolean isChargeableThrowable(ItemStack stack) {
        return isChargeableCreeper(stack) || isChargeableTnt(stack);
    }

    public static boolean isTeleportEnderman(ItemStack stack) {
        StoredMob mob = getStoredMob(stack);
        return MobData.isEnderman(mob) && !mob.baby();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown() && isChargeableThrowable(stack)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        if (player.isShiftKeyDown() && isTeleportEnderman(stack)) {
            if (!MJServerConfig.ENDERMAN_ENABLED.get()) {
                return InteractionResultHolder.pass(stack);
            }
            StoredMob mob = getStoredMob(stack);
            long remaining = MobData.remainingAbilityCooldown(mob, level.getGameTime());
            if (remaining > 0L) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.mob_jar.ability_cooldown",
                            MobData.formatTicks(remaining)), true);
                }
                return InteractionResultHolder.fail(stack);
            }
            if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                if (!this.teleportToSurface(serverLevel, serverPlayer)) {
                    serverPlayer.displayClientMessage(Component.translatable("message.mob_jar.enderman_no_space"), true);
                    return InteractionResultHolder.fail(stack);
                }
                StoredMob cooled = MobData.withAbilityCooldown(mob,
                        serverLevel.getGameTime() + MJServerConfig.ENDERMAN_COOLDOWN_SECONDS.get() * 20L);
                stack.set(MJDataComponents.STORED_MOB.get(), cooled);
                serverPlayer.setItemInHand(hand, stack);
                serverPlayer.displayClientMessage(Component.translatable("message.mob_jar.enderman_teleported"), true);
            }
            return InteractionResultHolder.success(stack);
        }

        return super.use(level, player, hand);
    }

    private boolean teleportToSurface(ServerLevel level, ServerPlayer player) {
        BlockPos base = player.blockPosition();
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base);
        int y = top.getY();
        if (y < level.getMinBuildHeight() || y + 1 >= level.getMaxBuildHeight()) {
            return false;
        }
        BlockPos target = new BlockPos(top.getX(), y, top.getZ());
        if (!level.isEmptyBlock(target) || !level.isEmptyBlock(target.above())) {
            return false;
        }
        player.teleportTo(level, target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        player.resetFallDistance();
        level.playSound(null, target, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return isChargeableThrowable(stack) ? MAX_CHARGE_USE_TICKS : 0;
    }

    public static float getChargeProgress(ItemStack stack, LivingEntity entity) {
        if (!isChargeableThrowable(stack)) {
            return 0.0F;
        }
        int usedTicks = stack.getUseDuration(entity) - entity.getUseItemRemainingTicks();
        return getChargeProgress(stack, usedTicks);
    }

    private static float getChargeProgress(ItemStack stack, int usedTicks) {
        boolean tnt = isChargeableTnt(stack);
        int chargeTicks = Math.max(5, (tnt ? MJServerConfig.TNT_CHARGE_TICKS : MJServerConfig.CREEPER_CHARGE_TICKS).get());
        int effective = Math.max(0, usedTicks);
        if ((tnt ? MJServerConfig.TNT_LOOP_CHARGE : MJServerConfig.CREEPER_LOOP_CHARGE).get()) {
            effective %= chargeTicks;
        } else {
            effective = Math.min(effective, chargeTicks);
        }
        return Math.min(1.0F, effective / (float) chargeTicks);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return isChargeableThrowable(stack) ? UseAnim.BOW : UseAnim.NONE;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player) || !isChargeableThrowable(stack)) {
            return;
        }
        int elapsed = this.getUseDuration(stack, player) - timeLeft;
        if (elapsed < 5) {
            return;
        }

        StoredMob mob = getStoredMob(stack);
        boolean isTnt = MobData.isTnt(mob);
        float progress = getChargeProgress(stack, elapsed);
        float maxDistance = (isTnt ? MJServerConfig.TNT_MAX_DISTANCE : MJServerConfig.CREEPER_MAX_DISTANCE).get();
        float maxSpeed = 1.0F + maxDistance * 0.07F;
        float speed = 0.30F + (maxSpeed - 0.30F) * progress * progress;

        if (isTnt) {
            if (MJServerConfig.TNT_THROW_WITH_JAR.get()) {
                ItemStack projectileStack = stack.copy();
                projectileStack.setCount(1);
                ThrownCreeperJar projectile = new ThrownCreeperJar(level, player, projectileStack,
                        false, maxDistance, 4.0F);
                projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                        speed, 1.0F);
                level.addFreshEntity(projectile);
            } else if (MJServerConfig.TNT_EXPLODE_ON_LANDING_WITHOUT_JAR.get()) {
                ThrownTnt projectile = new ThrownTnt(level, player, maxDistance);
                projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                        speed, 1.0F);
                level.addFreshEntity(projectile);
            } else {
                PrimedTnt tnt = new PrimedTnt(level, player.getX(), player.getEyeY() - 0.1D, player.getZ(), player);
                tnt.setDeltaMovement(player.getLookAngle().scale(speed));
                tnt.setFuse(80);
                level.addFreshEntity(tnt);
            }
        } else {
            ItemStack projectileStack = stack.copy();
            projectileStack.setCount(1);

            ThrownCreeperJar projectile = new ThrownCreeperJar(level, player, projectileStack,
                    MobData.isChargedCreeper(mob), maxDistance);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
                    speed, 1.0F);
            level.addFreshEntity(projectile);
        }

        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 0.8F);
    }

    public static ItemStack createFilled(StoredMob mob) {
        return createFilled(MJItems.MOB_JAR.get(), mob);
    }

    public static ItemStack createFilled(Item jarItem, StoredMob mob) {
        ItemStack stack = new ItemStack(jarItem);
        if (mob != null && !mob.isEmpty()) {
            stack.set(MJDataComponents.STORED_MOB.get(), mob);
        }
        return stack;
    }

    public static boolean tryCapture(Player player, Entity target, ItemStack stack, InteractionHand hand) {
        if (!(stack.getItem() instanceof MobJarItem jarItem)) {
            return false;
        }
        if (target instanceof PrimedTnt tnt) {
            if (jarItem instanceof MobConversionJarItem) {
                return false;
            }
            return jarItem.captureTnt(player, tnt, stack, hand);
        }
        if (!(target instanceof LivingEntity living) || living instanceof Player
                || !living.isAlive() || living.isRemoved()) {
            return false;
        }
        return jarItem.captureEntity(player, living, stack, hand);
    }

    private boolean captureTnt(Player player, PrimedTnt tnt, ItemStack stack, InteractionHand hand) {
        if (isFilled(stack) || tnt.isRemoved()) {
            return false;
        }
        if (player.level().isClientSide) {
            return true;
        }

        StoredMob captured = MobData.captureNonLiving(tnt);
        if (captured.isEmpty()) {
            return false;
        }

        ItemStack filled = withFluid(createFilled(this, captured), getFluid(stack));
        if (player.getAbilities().instabuild) {
            player.setItemInHand(hand, filled);
        } else {
            stack.shrink(1);
            if (stack.isEmpty()) {
                player.setItemInHand(hand, filled);
            } else if (!player.getInventory().add(filled)) {
                player.drop(filled, false);
            }
        }

        player.level().playSound(null, tnt.blockPosition(), SoundEvents.BOTTLE_FILL,
                SoundSource.NEUTRAL, 1.0F, 1.0F);
        tnt.discard();
        return true;
    }

    private boolean captureEntity(Player player, LivingEntity living, ItemStack stack, InteractionHand hand) {
        if (isFilled(stack)) {
            return false;
        }
        if (!player.level().isClientSide
                && living.getType().is(MJEntityTags.AQUATIC_ENTITY)
                && !hasWater(stack)) {
            player.displayClientMessage(Component.translatable("message.mob_jar.aquatic_needs_water"), true);
            return false;
        }
        if (!player.level().isClientSide && !this.canCapture(living)) {
            this.onCaptureRejected(player, living);
            return false;
        }
        if (player.level().isClientSide) {
            return true;
        }

        StoredMob captured = MobData.capture(living);
        if (captured.isEmpty()) {
            return false;
        }
        captured = this.prepareCapturedMob(captured, player.level());

        ItemStack filled = withFluid(createFilled(this, captured), getFluid(stack));
        if (player.getAbilities().instabuild) {
            player.setItemInHand(hand, filled);
        } else {
            stack.shrink(1);
            if (stack.isEmpty()) {
                player.setItemInHand(hand, filled);
            } else if (!player.getInventory().add(filled)) {
                player.drop(filled, false);
            }
        }

        player.level().playSound(null, living.blockPosition(), SoundEvents.BOTTLE_FILL,
                SoundSource.NEUTRAL, 1.0F, 1.0F);
        living.discard();
        return true;
    }

    protected boolean canCapture(LivingEntity living) {
        return true;
    }

    protected void onCaptureRejected(Player player, LivingEntity living) {
    }

    protected StoredMob prepareCapturedMob(StoredMob mob, Level level) {
        return mob;
    }

    @Override
    public Component getName(ItemStack stack) {
        StoredMob mob = getStoredMob(stack);
        if (mob.isEmpty()) {
            return super.getName(stack);
        }

        Component custom = MobData.customName(mob);
        if (custom != null) {
            return custom;
        }

        Component species = MobData.speciesName(mob);
        Component variant = MobData.variantName(mob);
        String nameKey = this.filledNameKey();
        if (variant != null) {
            return Component.translatable(nameKey + ".filled.variant", species, variant);
        }
        return Component.translatable(nameKey + ".filled", species);
    }

    private String filledNameKey() {
        String id = this.getDescriptionId();
        return id.startsWith("block.") ? "item." + id.substring("block.".length()) : id;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        StoredMob mob = getStoredMob(stack);

        if (mob.isEmpty()) {
            if (player == null || !player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }
            return super.useOn(context);
        }

        if (player != null && !player.isShiftKeyDown() && VillagerTrading.isVillager(mob, context.getLevel())) {
            if (context.getLevel().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (context.getLevel() instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
                InteractionResult result = VillagerTrading.tryOpen(serverLevel, serverPlayer, stack, context, mob);
                if (result != null) {
                    return result;
                }
            }
        }

        if (player != null && player.isShiftKeyDown()) {
            return super.useOn(context);
        }

        if (context.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
            MobData.ReleaseResult result = MobData.release(serverLevel, spawnPos, mob);
            if (result != MobData.ReleaseResult.SUCCESS) {
                String key = result == MobData.ReleaseResult.NO_SPACE
                        ? "message.mob_jar.no_space"
                        : "message.mob_jar.release_failed";
                if (player != null) {
                    player.displayClientMessage(Component.translatable(key), true);
                }
                return InteractionResult.FAIL;
            }
            if (this instanceof MobConversionJarItem) {
                for (ItemStack input : MobConversionData.inputs(mob, serverLevel.registryAccess())) {
                    if (!input.isEmpty()) {
                        Block.popResource(serverLevel, spawnPos, input.copy());
                    }
                }
            }
            if (player != null) {
                player.setItemInHand(context.getHand(), withFluid(new ItemStack(this), getFluid(stack)));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        StoredMob mob = getStoredMob(stack);
        if (mob.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey("empty")).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(tooltipKey("usage.empty")).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        tooltip.add(Component.translatable("tooltip.mob_jar.contains", MobData.speciesName(mob))
                .withStyle(ChatFormatting.GRAY));
        Component variant = MobData.variantName(mob);
        if (variant != null) {
            tooltip.add(Component.translatable("tooltip.mob_jar.variant", variant)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (mob.baby()) {
            tooltip.add(Component.translatable("tooltip.mob_jar.baby").withStyle(ChatFormatting.GRAY));
            long remaining = MobData.remainingGrowthTicks(mob);
            if (remaining > 0L) {
                tooltip.add(Component.translatable("tooltip.mob_jar.growth_time",
                        MobData.formatTicks(remaining)).withStyle(ChatFormatting.GRAY));
            }
        }
        if (isChargeableCreeper(stack)) {
            tooltip.add(Component.translatable("tooltip.mob_jar.creeper_throw").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (isChargeableTnt(stack)) {
            tooltip.add(Component.translatable("tooltip.mob_jar.tnt_throw").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (isTeleportEnderman(stack)) {
            tooltip.add(Component.translatable("tooltip.mob_jar.enderman_teleport").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable(tooltipKey("usage")).withStyle(ChatFormatting.DARK_GRAY));
    }

    protected String tooltipKey(String key) {
        return "tooltip.mob_jar." + key;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isFilled(stack);
    }
}
