package com.chinaex123.mob_jar.item;

import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class MobGrowthJarItem extends MobJarItem {

    public MobGrowthJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean canCapture(LivingEntity living) {
        if (!living.isBaby()) {
            return false;
        }
        return !MJServerConfig.GROWTH_ONLY_FRIENDLY.get()
                || living.getType().getCategory().isFriendly();
    }

    @Override
    protected void onCaptureRejected(Player player, LivingEntity living) {
        String key = living.isBaby()
                ? "message.mob_jar.growth_friendly_only"
                : "message.mob_jar.growth_baby_only";
        player.displayClientMessage(Component.translatable(key), true);
    }

    @Override
    protected StoredMob prepareCapturedMob(StoredMob mob, Level level) {
        long seconds = Math.max(1L, MJServerConfig.GROWTH_TIME_SECONDS.get());
        return MobData.withGrowthTimer(mob, seconds * 20L);
    }

    @Override
    protected String tooltipKey(String key) {
        return "tooltip.mob_jar.growth." + key;
    }
}
