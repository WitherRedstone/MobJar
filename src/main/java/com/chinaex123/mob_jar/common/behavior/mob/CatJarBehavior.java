package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 猫/豹猫罐
 * <p>
 * 放置后驱散附近的苦力怕；驯服的猫还可以每天送一次礼物。
 */
public final class CatJarBehavior implements MobJarBehavior {

    private static final long GIFT_COOLDOWN_TICKS = 20L * 60L * 20L;

    private final boolean ocelot;

    public CatJarBehavior(boolean ocelot) {
        this.ocelot = ocelot;
    }

    @Override
    public InteractionResult onUseWithoutItem(MobJarContext context, Player player) {
        if (this.ocelot) {
            return InteractionResult.PASS;
        }
        if (!MJServerConfig.CAT_ENABLED.get()) {
            return InteractionResult.PASS;
        }
        if (context.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (!MobData.isTamedCat(context.mob())) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.cat_not_tamed"), true);
            return InteractionResult.SUCCESS;
        }
        if (AbilityCooldowns.isOnCooldown(context, serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel level = context.serverLevel();
        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(BuiltInLootTables.CAT_MORNING_GIFT);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(context.pos()))
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.GIFT);

        ItemStack gift = table.getRandomItems(params).stream()
                .filter(stack -> !stack.isEmpty())
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (gift.isEmpty()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.cat_gift_empty"), true);
            return InteractionResult.SUCCESS;
        }

        if (!player.getInventory().add(gift)) {
            player.drop(gift, false);
        }
        AbilityCooldowns.start(context, (int) GIFT_COOLDOWN_TICKS);
        level.playSound(null, context.pos(), SoundEvents.CAT_PURR,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.CAT_ENABLED.get()) {
            return List.of();
        }
        int width = MJServerConfig.CAT_SCARE_RANGE_XZ.get() * 2;
        int height = MJServerConfig.CAT_SCARE_RANGE_Y.get() * 2;
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.mob_jar.jade.cat_range", width, height, width));
        lines.addAll(AbilityCooldowns.jade(context));
        return lines;
    }
}
