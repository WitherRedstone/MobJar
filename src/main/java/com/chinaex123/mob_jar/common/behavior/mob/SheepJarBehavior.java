package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.AbilityCooldowns;
import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

import java.util.List;

/**
 * 羊罐
 * <p>
 * 剪刀剪羊毛，产出对应颜色羊毛；冷却结束后重新长毛。
 * 可用 CDR_SHEEP 喂食缩短剪毛冷却。
 */
public final class SheepJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.SHEEP_ENABLED.get()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean shearing = stack.is(Items.SHEARS);
        boolean feeding = stack.is(MJItemTags.CDR_SHEEP);
        boolean dyeing = stack.getItem() instanceof DyeItem;
        if (!shearing && !feeding && !dyeing) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return ItemInteractionResult.SUCCESS;
        }

        if (dyeing) {
            DyeColor dyeColor = ((DyeItem) stack.getItem()).getDyeColor();
            context.jar().setStoredMob(MobData.withSheepColor(context.mob(), dyeColor.getId()));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            context.level().playSound(null, context.pos(), SoundEvents.DYE_USE,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            return ItemInteractionResult.SUCCESS;
        }

        if (context.mob().baby()) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.sheep_baby"), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (feeding) {
            AbilityCooldowns.feed(context, stack, player, MJItemTags.CDR_SHEEP,
                    MJServerConfig.SHEEP_FEED_REDUCTION.get());
            return ItemInteractionResult.SUCCESS;
        }

        if (MobData.isSheepSheared(context.mob())) {
            AbilityCooldowns.isOnCooldown(context, serverPlayer);
            return ItemInteractionResult.SUCCESS;
        }

        int colorId = MobData.sheepColor(context.mob());
        DyeColor color = DyeColor.byId(colorId);
        ResourceLocation woolId = ResourceLocation.withDefaultNamespace(color.getName() + "_wool");
        Item woolItem = BuiltInRegistries.ITEM.get(woolId);
        if (woolItem == Items.AIR) {
            woolItem = Items.WHITE_WOOL;
        }

        int count = 1 + player.getRandom().nextInt(3);
        ItemStack wool = new ItemStack(woolItem, count);
        if (!player.getInventory().add(wool)) {
            player.drop(wool, false);
        }

        stack.hurtAndBreak(1, player,
                hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

        int cooldownTicks = MJServerConfig.SHEEP_COOLDOWN_SECONDS.get() * 20;
        context.jar().setStoredMob(MobData.withAbilityCooldown(
                MobData.withSheepSheared(context.mob(), true),
                context.level().getGameTime() + cooldownTicks));
        context.level().playSound(null, context.pos(), SoundEvents.SHEEP_SHEAR,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.SHEEP_ENABLED.get() || !MobData.isSheepSheared(context.mob())) {
            return;
        }

        long until = MobData.abilityCooldownUntil(context.mob());
        if (until <= 0L) {
            AbilityCooldowns.start(context, MJServerConfig.SHEEP_COOLDOWN_SECONDS.get() * 20);
            return;
        }

        if (MobData.remainingAbilityCooldown(context.mob(), context.level().getGameTime()) <= 0L) {
            context.jar().setStoredMob(MobData.withAbilityCooldown(
                    MobData.withSheepSheared(context.mob(), false), 0L));
            context.level().playSound(null, context.pos(), SoundEvents.SHEEP_AMBIENT,
                    SoundSource.BLOCKS, 0.8F, 1.0F);
        }
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.SHEEP_ENABLED.get()) {
            return List.of();
        }
        return AbilityCooldowns.jade(context);
    }
}
