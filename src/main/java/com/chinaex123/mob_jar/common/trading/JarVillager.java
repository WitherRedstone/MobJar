package com.chinaex123.mob_jar.common.trading;

import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class JarVillager extends Villager {

    @Nullable
    private Consumer<StoredMob> saveCallback;

    public JarVillager(Level level) {
        super(EntityType.VILLAGER, level);
    }

    public static JarVillager create(ServerLevel level, StoredMob mob, Consumer<StoredMob> saveCallback) {
        JarVillager villager = new JarVillager(level);
        villager.load(mob.entityData());
        villager.setSaveCallback(saveCallback);
        villager.setInvulnerable(true);
        villager.setPersistenceRequired();
        return villager;
    }

    public void setSaveCallback(Consumer<StoredMob> saveCallback) {
        this.saveCallback = saveCallback;
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        boolean wasTrading = this.getTradingPlayer() != null;
        super.setTradingPlayer(player);
        if (wasTrading && player == null && !this.level().isClientSide) {
            saveToJar();
        }
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        super.notifyTrade(offer);
        if (!this.level().isClientSide) {
            levelUpIfNeeded();
            saveToJar();
        }
    }

    private void levelUpIfNeeded() {
        int level = this.getVillagerData().getLevel();
        while (VillagerData.canLevelUp(level)
                && this.getVillagerXp() >= VillagerData.getMaxXpPerLevel(level)) {
            level++;
            this.setVillagerData(this.getVillagerData().setLevel(level));
            this.updateTrades();
        }
    }

    public void restockIfNeeded() {
        if (!this.level().isClientSide && this.shouldRestock()) {
            this.restock();
        }
    }

    private void saveToJar() {
        if (this.saveCallback == null) {
            return;
        }
        StoredMob updated = MobData.capture(this);
        if (!updated.isEmpty()) {
            this.saveCallback.accept(updated);
        }
    }
}
