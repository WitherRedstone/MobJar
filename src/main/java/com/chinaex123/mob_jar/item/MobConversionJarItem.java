package com.chinaex123.mob_jar.item;

import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipes;
import com.chinaex123.mob_jar.data.mob_data.MobConversionData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class MobConversionJarItem extends MobJarItem {

    public MobConversionJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean canCapture(LivingEntity living) {
        return MobConversionRecipes.findForEntity(living.level(), living.getType().toShortString()).isPresent();
    }

    @Override
    protected void onCaptureRejected(Player player, LivingEntity living) {
        player.displayClientMessage(Component.translatable("message.mob_jar.conversion_no_recipe"), true);
    }

    @Override
    protected StoredMob prepareCapturedMob(StoredMob mob, Level level) {
        return MobConversionData.clear(mob);
    }

    @Override
    protected String tooltipKey(String key) {
        return "tooltip.mob_jar.conversion." + key;
    }
}
