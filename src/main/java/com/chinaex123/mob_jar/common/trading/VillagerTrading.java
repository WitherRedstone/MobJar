package com.chinaex123.mob_jar.common.trading;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Optional;

public final class VillagerTrading {

    private VillagerTrading() {
    }

    public static boolean isVillager(StoredMob mob, Level level) {
        Entity entity = MobData.createEntity(mob, level);
        return entity instanceof Villager;
    }

    public static boolean isWanderingTrader(StoredMob mob, Level level) {
        Entity entity = MobData.createEntity(mob, level);
        return entity instanceof WanderingTrader;
    }

    @Nullable
    public static InteractionResult tryOpen(ServerLevel level, ServerPlayer player, ItemStack jarStack,
            UseOnContext context, StoredMob storedMob) {
        Entity entity = MobData.createEntity(storedMob, level);
        if (!(entity instanceof Villager villager)) {
            return null;
        }

        BlockPos pos = context.getClickedPos();
        Optional<Holder<PoiType>> poi = level.getPoiManager().getType(pos);
        if (poi.isEmpty()) {
            return null;
        }

        VillagerProfession matched = findProfession(poi.get());
        if (matched == null) {
            return null;
        }

        JarVillager jarVillager = JarVillager.create(level, storedMob,
                updated -> jarStack.set(MJDataComponents.STORED_MOB.get(), updated));
        return openTrade(player, jarVillager, matched, pos);
    }

    public static InteractionResult tryOpenWithWorkstation(ServerLevel level, ServerPlayer player,
            MobJarBlockEntity jar, ItemStack station) {
        Entity entity = MobData.createEntity(jar.getStoredMob(), level);
        if (!(entity instanceof Villager villager)) {
            return InteractionResult.PASS;
        }

        if (station.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_no_workstation"), true);
            return InteractionResult.SUCCESS;
        }

        if (!(station.getItem() instanceof BlockItem blockItem)) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_not_workstation"), true);
            return InteractionResult.SUCCESS;
        }

        Optional<VillagerProfession> matched = professionFor(blockItem.getBlock().defaultBlockState());
        if (matched.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_not_workstation"), true);
            return InteractionResult.SUCCESS;
        }

        if (isLocked(villager) && villager.getVillagerData().getProfession() != matched.get()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_locked"), true);
            return InteractionResult.SUCCESS;
        }

        JarVillager jarVillager = JarVillager.create(level, jar.getStoredMob(), updated -> {
            if (level.getBlockEntity(jar.getBlockPos()) == jar) {
                jar.setStoredMob(updated);
            }
        });
        return openTrade(player, jarVillager, matched.get(), jar.getBlockPos());
    }

    public static InteractionResult tryOpenWanderingTrader(ServerLevel level, ServerPlayer player,
            MobJarBlockEntity jar) {
        JarWanderingTrader trader = JarWanderingTrader.create(level, jar.getStoredMob(), updated -> {
            if (level.getBlockEntity(jar.getBlockPos()) != jar || updated.isEmpty()) {
                return;
            }
            StoredMob current = jar.getStoredMob();
            if (current.isEmpty()) {
                return;
            }
            long remaining = MobData.remainingEscapeTicks(current);
            if (remaining <= 0L) {
                remaining = MobData.wanderingTraderEscapeTicks();
            }
            jar.setStoredMob(MobData.withEscapeTicks(updated, remaining));
        });

        if (trader.isBaby()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.wandering_trader_baby"), true);
            return InteractionResult.SUCCESS;
        }

        trader.moveTo(jar.getBlockPos().getX() + 0.5D, jar.getBlockPos().getY() + 1.0D,
                jar.getBlockPos().getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);

        MerchantOffers offers = trader.getOffers();
        if (offers.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.wandering_trader_no_trades"), true);
            return InteractionResult.SUCCESS;
        }

        trader.setTradingPlayer(player);
        trader.openTradingScreen(player, trader.getDisplayName(), 1);
        return InteractionResult.SUCCESS;
    }

    public static boolean canChangeProfession(StoredMob mob, Level level) {
        Entity entity = MobData.createEntity(mob, level);
        if (!(entity instanceof Villager villager)) {
            return false;
        }
        return !villager.isBaby()
                && villager.getVillagerData().getProfession() != VillagerProfession.NITWIT
                && !isLocked(villager);
    }

    public static boolean isLocked(StoredMob mob, Level level) {
        Entity entity = MobData.createEntity(mob, level);
        return entity instanceof Villager villager && isLocked(villager);
    }

    public static boolean canStoreWorkstation(StoredMob mob, Level level, VillagerProfession profession) {
        Entity entity = MobData.createEntity(mob, level);
        if (!(entity instanceof Villager villager)) {
            return false;
        }
        if (villager.isBaby() || villager.getVillagerData().getProfession() == VillagerProfession.NITWIT) {
            return false;
        }
        return !isLocked(villager) || villager.getVillagerData().getProfession() == profession;
    }

    public static void clearProfessionIfUnlocked(ServerLevel level, MobJarBlockEntity jar) {
        Entity entity = MobData.createEntity(jar.getStoredMob(), level);
        if (!(entity instanceof Villager villager) || isLocked(villager)) {
            return;
        }

        VillagerData data = villager.getVillagerData();
        if (data.getProfession() == VillagerProfession.NONE) {
            return;
        }

        villager.setVillagerData(data.setProfession(VillagerProfession.NONE).setLevel(1));
        villager.setVillagerXp(0);
        StoredMob updated = MobData.capture(villager);
        if (!updated.isEmpty()) {
            jar.setStoredMob(updated);
        }
    }

    @Nullable
    public static StoredMob installWorkstation(ServerLevel level, MobJarBlockEntity jar,
            VillagerProfession profession) {
        Entity entity = MobData.createEntity(jar.getStoredMob(), level);
        if (!(entity instanceof Villager villager)) {
            return null;
        }

        if (isLocked(villager)) {
            if (villager.getVillagerData().getProfession() != profession) {
                return null;
            }
        } else {
            applyProfession(villager, profession);
        }

        StoredMob updated = MobData.capture(villager);
        return updated.isEmpty() ? null : updated;
    }

    public static Optional<VillagerProfession> professionFor(BlockState state) {
        Optional<Holder<PoiType>> poi = PoiTypes.forState(state);
        if (poi.isEmpty()) {
            return Optional.empty();
        }
        VillagerProfession profession = findProfession(poi.get());
        return profession == null ? Optional.empty() : Optional.of(profession);
    }

    public static boolean isLocked(Villager villager) {
        if (villager.getVillagerXp() > 0) {
            return true;
        }
        for (MerchantOffer offer : villager.getOffers()) {
            if (offer.getUses() > 0) {
                return true;
            }
        }
        return false;
    }

    private static void applyProfession(Villager villager, VillagerProfession profession) {
        VillagerData data = villager.getVillagerData();
        if (data.getProfession() == profession) {
            return;
        }
        villager.setVillagerData(data.setProfession(profession).setLevel(1));
        villager.setVillagerXp(0);
    }

    private static InteractionResult openTrade(ServerPlayer player, JarVillager villager,
            VillagerProfession profession, BlockPos pos) {
        if (villager.isBaby()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_baby"), true);
            return InteractionResult.SUCCESS;
        }

        if (villager.getVillagerData().getProfession() == VillagerProfession.NITWIT) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_nitwit"), true);
            return InteractionResult.SUCCESS;
        }

        if (!isLocked(villager)) {
            applyProfession(villager, profession);
        }

        villager.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                player.getYRot() + 180.0F, 0.0F);

        villager.restockIfNeeded();

        MerchantOffers offers = villager.getOffers();
        if (offers.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.mob_jar.villager_no_trades"), true);
            return InteractionResult.SUCCESS;
        }

        villager.setTradingPlayer(player);
        villager.openTradingScreen(player, villager.getDisplayName(), villager.getVillagerData().getLevel());
        return InteractionResult.SUCCESS;
    }

    @Nullable
    private static VillagerProfession findProfession(Holder<PoiType> poi) {
        for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            if (profession != VillagerProfession.NONE
                    && profession != VillagerProfession.NITWIT
                    && profession.heldJobSite().test(poi)) {
                return profession;
            }
        }
        return null;
    }
}
