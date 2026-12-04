package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * 僵尸村民罐
 * <p>
 * 放入一个金苹果和任意一瓶虚弱药水，然后等待配置的治愈时长。
 * 罐内储放的生物会转变为一名无业村民。
 */
public final class ZombieVillagerJarBehavior implements MobJarBehavior {

    private static final String GOLDEN_APPLE_KEY = "zombie_cure_golden_apple";
    private static final String POTION_KEY = "zombie_cure_potion";

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (!MJServerConfig.ZOMBIE_VILLAGER_ENABLED.get() || player == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean apple = stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
        boolean potion = isWeaknessPotion(stack);
        if (!apple && !potion) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (MobData.zombieCureTicks(context.mob()) > 0L) {
            return ItemInteractionResult.SUCCESS;
        }

        ItemStack storedApple = context.jar().getBehaviorItem(GOLDEN_APPLE_KEY);
        ItemStack storedPotion = context.jar().getBehaviorItem(POTION_KEY);

        if (apple) {
            if (storedPotion.isEmpty()) {
                store(context, GOLDEN_APPLE_KEY, stack, player);
            } else {
                store(context, GOLDEN_APPLE_KEY, stack, player);
                startCure(context, player);
            }
            return ItemInteractionResult.SUCCESS;
        }

        if (storedApple.isEmpty()) {
            store(context, POTION_KEY, stack, player);
        } else {
            store(context, POTION_KEY, stack, player);
            startCure(context, player);
        }
        return ItemInteractionResult.SUCCESS;
    }

    private static void store(MobJarContext context, String key, ItemStack stack, Player player) {
        ItemStack previous = context.jar().getBehaviorItem(key);
        if (!previous.isEmpty()) {
            Block.popResource(context.level(), context.pos(), previous.copy());
        }
        context.jar().setBehaviorItem(key, stack.copyWithCount(1));
        consumeOne(stack, player);
    }

    private static void consumeOne(ItemStack stack, Player player) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    private void startCure(MobJarContext context, Player player) {
        StoredMob curing = MobData.withZombieCureTicks(context.mob(),
                Math.max(1L, MJServerConfig.ZOMBIE_VILLAGER_CURE_SECONDS.get()) * 20L);
        context.jar().setStoredMob(curing);
        context.level().playSound(null, context.pos(), SoundEvents.ZOMBIE_VILLAGER_CURE,
                SoundSource.BLOCKS, 1.0F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.mob_jar.zombie_cure_started"), true);
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!MJServerConfig.ZOMBIE_VILLAGER_ENABLED.get()) {
            return;
        }
        long left = MobData.zombieCureTicks(context.mob());
        if (left <= 0L || context.level().getGameTime() % 20L != 0L) {
            return;
        }
        left -= 20L;
        if (left > 0L) {
            context.jar().setStoredMob(MobData.withZombieCureTicks(context.mob(), left));
            return;
        }

        context.jar().setBehaviorItem(GOLDEN_APPLE_KEY, ItemStack.EMPTY);
        context.jar().setBehaviorItem(POTION_KEY, ItemStack.EMPTY);
        context.jar().setStoredMob(MobData.curedVillager(context.mob()));
        context.level().playSound(null, context.pos(), SoundEvents.VILLAGER_CELEBRATE,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public List<ItemStack> getOrbitItems(MobJarContext context) {
        List<ItemStack> items = new ArrayList<>();
        ItemStack apple = context.jar().getBehaviorItem(GOLDEN_APPLE_KEY);
        ItemStack potion = context.jar().getBehaviorItem(POTION_KEY);
        if (!apple.isEmpty()) {
            items.add(apple.copy());
        }
        if (!potion.isEmpty()) {
            items.add(potion.copy());
        }
        return items;
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.ZOMBIE_VILLAGER_ENABLED.get()) {
            return List.of();
        }
        long ticks = MobData.zombieCureTicks(context.mob());
        if (ticks <= 0L) {
            return List.of();
        }
        return List.of(Component.translatable("tooltip.mob_jar.jade.zombie_cure",
                MobData.formatTicks(ticks)));
    }

    @Override
    public List<ItemStack> getExtraDrops(MobJarContext context) {
        if (MobData.zombieCureTicks(context.mob()) > 0L) {
            return List.of();
        }
        List<ItemStack> drops = new ArrayList<>();
        ItemStack apple = context.jar().getBehaviorItem(GOLDEN_APPLE_KEY);
        ItemStack potion = context.jar().getBehaviorItem(POTION_KEY);
        if (!apple.isEmpty()) {
            drops.add(apple.copy());
        }
        if (!potion.isEmpty()) {
            drops.add(potion.copy());
        }
        return drops;
    }

    private static boolean isWeaknessPotion(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.getEffect().value() == MobEffects.WEAKNESS.value()) {
                return true;
            }
        }
        return false;
    }
}
