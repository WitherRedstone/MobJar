package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 山羊罐
 * <p>
 * 会周期性地破坏其作用半径内一个随机且通过了白名单校验的方块，
 * 并有小概率掉落一只山羊角，同时使罐中所展示的山羊少一只角。
 */
public final class GoatJarBehavior implements MobJarBehavior {

    private static final Set<Block> HARDCODED_BLACKLIST = Set.of(
            Blocks.BEDROCK,
            Blocks.REINFORCED_DEEPSLATE,
            Blocks.COMMAND_BLOCK,
            Blocks.CHAIN_COMMAND_BLOCK,
            Blocks.REPEATING_COMMAND_BLOCK,
            Blocks.STRUCTURE_BLOCK,
            Blocks.STRUCTURE_VOID,
            Blocks.JIGSAW,
            Blocks.BARRIER,
            Blocks.LIGHT,
            Blocks.END_PORTAL,
            Blocks.END_GATEWAY,
            Blocks.END_PORTAL_FRAME);

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.GOAT_ENABLED.get() || !stack.is(MJItemTags.CDR_GOAT)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob mob = context.mob();
        int steps = MobData.goatRangeSteps(mob);
        if (steps >= MobData.GOAT_RANGE_MAX_STEPS) {
            player.displayClientMessage(
                    Component.translatable("message.mob_jar.goat_range_max"), true);
            return ItemInteractionResult.SUCCESS;
        }

        StoredMob upgraded = MobData.withGoatRangeSteps(mob, steps + 1);
        context.jar().setStoredMob(upgraded);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        int diameter = MobData.goatRangeDiameter(upgraded);
        player.displayClientMessage(Component.translatable(
                "message.mob_jar.goat_range_expanded", diameter, diameter, diameter), true);
        context.level().playSound(null, context.pos(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(),
                SoundSource.BLOCKS, 0.7F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.GOAT_ENABLED.get()) {
            return;
        }
        int interval = MJServerConfig.GOAT_BREAK_INTERVAL_TICKS.get();
        if (context.level().getGameTime() % interval != 0L) {
            return;
        }

        int radius = (int) Math.floor(MobData.goatRangeRadius(context.mob()));
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                context.pos().offset(-radius, -radius, -radius),
                context.pos().offset(radius, radius, radius))) {
            if (pos.equals(context.pos())) {
                continue;
            }
            BlockState state = context.level().getBlockState(pos);
            if (state.isAir()
                    || state.getBlock() instanceof com.chinaex123.mob_jar.block.MobJarBlock
                    || state.getDestroySpeed(context.level(), pos) < 0.0F) {
                continue;
            }
            if (allows(state)) {
                candidates.add(pos.immutable());
            }
        }
        if (candidates.isEmpty()) {
            return;
        }

        BlockPos target = candidates.get(context.level().random.nextInt(candidates.size()));
        if (!context.level().destroyBlock(target, true)) {
            return;
        }
        context.level().playSound(null, target, SoundEvents.GOAT_RAM_IMPACT,
                SoundSource.BLOCKS, 0.8F, 1.0F);

        if (context.level().random.nextFloat() < MJServerConfig.GOAT_HORN_DROP_CHANCE.get().floatValue()) {
            dropHorn(context);
        }
    }

    private boolean allows(BlockState state) {
        if (HARDCODED_BLACKLIST.contains(state.getBlock())) {
            return false;
        }
        List<? extends String> blacklist = MJServerConfig.GOAT_BLOCK_BLACKLIST.get();
        for (String entry : blacklist) {
            if (matches(state, entry)) {
                return false;
            }
        }
        List<? extends String> whitelist = MJServerConfig.GOAT_BLOCK_WHITELIST.get();
        if (whitelist.isEmpty()) {
            return true;
        }
        for (String entry : whitelist) {
            if (matches(state, entry)) {
                return true;
            }
        }
        return false;
    }

    private boolean matches(BlockState state, String entry) {
        if (entry == null || entry.isBlank()) {
            return false;
        }
        String text = entry.trim();
        if (text.startsWith("#")) {
            ResourceLocation id = ResourceLocation.tryParse(text.substring(1));
            return id != null && state.is(BlockTags.create(id));
        }
        ResourceLocation id = ResourceLocation.tryParse(text);
        return id != null && id.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private void dropHorn(MobJarContext context) {
        Entity entity = MobData.createEntity(context.mob(), context.level());
        if (!(entity instanceof Goat goat)) {
            return;
        }
        goat.moveTo(context.pos().getX() + 0.5D, context.pos().getY() + 0.5D,
                context.pos().getZ() + 0.5D, 0.0F, 0.0F);
        if (!goat.dropHorn()) {
            return;
        }

        CompoundTag data = context.mob().entityData().copy();
        data.putBoolean("HasLeftHorn", goat.hasLeftHorn());
        data.putBoolean("HasRightHorn", goat.hasRightHorn());
        StoredMob updated = new StoredMob(data, context.mob().entityId(),
                context.mob().customName(), context.mob().variant(),
                context.mob().maxHealth(), context.mob().baby());
        context.jar().setStoredMob(updated);
        context.level().playSound(null, context.pos(), SoundEvents.GOAT_HORN_BREAK,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.GOAT_ENABLED.get()) {
            return List.of();
        }
        int diameter = MobData.goatRangeDiameter(context.mob());
        return List.of(
                Component.translatable("tooltip.mob_jar.jade.goat_range",
                        diameter, diameter, diameter),
                Component.translatable("tooltip.mob_jar.jade.goat_horns",
                        MobData.goatHornCount(context.mob())));
    }
}
