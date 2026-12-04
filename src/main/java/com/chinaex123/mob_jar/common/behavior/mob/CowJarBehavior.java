package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;

/**
 * 牛和哞菇罐
 * <p>
 * 空桶挤奶；哞菇还可以用碗获得蘑菇煲，均无冷却。
 */
public final class CowJarBehavior implements MobJarBehavior {

    private final boolean mooshroom;

    public CowJarBehavior(boolean mooshroom) {
        this.mooshroom = mooshroom;
    }

    @Override
    public boolean handlesBucketUse(ItemStack stack) {
        return stack.is(Items.BUCKET);
    }

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
                                           Player player, InteractionHand hand) {
        if (!MJServerConfig.COW_ENABLED.get()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean milk = stack.is(Items.BUCKET);
        boolean stew = this.mooshroom && stack.is(Items.BOWL);
        if (!milk && !stew) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player == null) {
            return ItemInteractionResult.SUCCESS;
        }
        if (context.mob().baby()) {
            return ItemInteractionResult.SUCCESS;
        }

        ItemStack result = new ItemStack(milk ? Items.MILK_BUCKET : Items.MUSHROOM_STEW);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));

        if (milk) {
            context.level().playSound(null, context.pos(),
                    this.mooshroom ? SoundEvents.MOOSHROOM_MILK : SoundEvents.COW_MILK,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            context.level().playSound(null, context.pos(), SoundEvents.MOOSHROOM_EAT,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.SUCCESS;
    }
}
