package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 嗅探兽罐
 * <p>
 * 空手右键按原版 sniffer_digging 战利品表挖出一个物品。
 * 可用 CDR_SNIFFER 喂食缩短挖掘冷却。
 */
public final class SnifferJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.SNIFFER_ENABLED.get() || !stack.is(MJItemTags.CDR_SNIFFER)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_SNIFFER,
                MJServerConfig.SNIFFER_FEED_REDUCTION.get());
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (!MJServerConfig.SNIFFER_ENABLED.get()) {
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

        ServerLevel level = context.serverLevel();
        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(BuiltInLootTables.SNIFFER_DIGGING);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(context.pos()))
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.GIFT);

        ItemStack result = table.getRandomItems(params).stream()
                .filter(stack -> !stack.isEmpty())
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (result.isEmpty()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.sniffer_nothing"), true);
            return InteractionResult.SUCCESS;
        }

        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        AbilityCooldowns.start(context, MJServerConfig.SNIFFER_COOLDOWN_SECONDS.get() * 20);
        level.playSound(null, context.pos(), SoundEvents.SNIFFER_DIGGING,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.SNIFFER_ENABLED.get()) {
            return List.of();
        }
        return AbilityCooldowns.jade(context);
    }
}
