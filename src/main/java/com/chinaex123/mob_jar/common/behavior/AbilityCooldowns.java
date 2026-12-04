package com.chinaex123.mob_jar.common.behavior;

import com.chinaex123.mob_jar.data.mob_data.MobData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class AbilityCooldowns {

    private AbilityCooldowns() {
    }

    static long remaining(MobJarContext context) {
        return MobData.remainingAbilityCooldown(context.mob(), context.level().getGameTime());
    }

    public static boolean isOnCooldown(MobJarContext context, ServerPlayer player) {
        long remaining = remaining(context);
        if (remaining <= 0L) {
            return false;
        }
        player.displayClientMessage(
                Component.translatable("message.mob_jar.ability_cooldown",
                        MobData.formatTicks(remaining)),
                true);
        return true;
    }

    public static void start(MobJarContext context, int cooldownTicks) {
        long until = context.level().getGameTime() + Math.max(0, cooldownTicks);
        context.jar().setStoredMob(MobData.withAbilityCooldown(context.mob(), until));
    }

    public static List<Component> jade(MobJarContext context) {
        long remaining = remaining(context);
        if (remaining <= 0L) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.cooldown",
                MobData.formatTicks(remaining)));
    }

    public static void feed(MobJarContext context, ItemStack stack, Player player,
                            TagKey<Item> tag, double reduction) {
        if (context.isClientSide()) {
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        long remaining = remaining(context);
        if (remaining <= 0L) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.ability_no_cooldown"), true);
            return;
        }
        long floor = MobData.cooldownReductionFloorTicks();
        if (remaining <= floor) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.mob_jar.cooldown_too_short",
                            MobData.formatTicks(floor)), true);
            return;
        }

        context.jar().setStoredMob(MobData.reduceAbilityCooldown(context.mob(),
                context.level().getGameTime(), reduction));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.GENERIC_EAT,
                SoundSource.BLOCKS, 1.0F, 1.0F);

        int percent = (int) Math.round(reduction * 100.0D);
        serverPlayer.displayClientMessage(
                Component.translatable("message.mob_jar.ability_fed", percent), true);
    }

    public static void playReadySound(MobJarContext context) {
        context.level().playSound(null, context.pos(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.BLOCKS, 0.8F, 1.0F);
    }
}
