package com.chinaex123.mob_jar.common.trading;

import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class JarWanderingTrader extends WanderingTrader {

    @Nullable
    private Consumer<StoredMob> saveCallback;

    public JarWanderingTrader(Level level) {
        super(EntityType.WANDERING_TRADER, level);
    }

    public static JarWanderingTrader create(ServerLevel level, StoredMob mob, Consumer<StoredMob> saveCallback) {
        JarWanderingTrader trader = new JarWanderingTrader(level);
        trader.load(mob.entityData());
        trader.setSaveCallback(saveCallback);
        trader.setInvulnerable(true);
        trader.setPersistenceRequired();
        return trader;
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
            saveToJar();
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
