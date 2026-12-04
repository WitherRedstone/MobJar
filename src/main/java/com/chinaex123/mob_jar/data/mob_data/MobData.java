package com.chinaex123.mob_jar.data.mob_data;

import com.chinaex123.mob_jar.config.MJServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public final class MobData {

    public static final String WANDERING_TRADER_ID = "minecraft:wandering_trader";
    public static final String VILLAGER_ID = "minecraft:villager";
    public static final String ALLAY_ID = "minecraft:allay";
    public static final String ARMADILLO_ID = "minecraft:armadillo";
    public static final String BAT_ID = "minecraft:bat";
    public static final String RABBIT_ID = "minecraft:rabbit";
    public static final String DOLPHIN_ID = "minecraft:dolphin";
    public static final String SNOW_GOLEM_ID = "minecraft:snow_golem";
    public static final String AXOLOTL_ID = "minecraft:axolotl";
    public static final String PUFFERFISH_ID = "minecraft:pufferfish";
    public static final String COW_ID = "minecraft:cow";
    public static final String MOOSHROOM_ID = "minecraft:mooshroom";
    public static final String SQUID_ID = "minecraft:squid";
    public static final String GLOW_SQUID_ID = "minecraft:glow_squid";
    public static final String TURTLE_ID = "minecraft:turtle";
    public static final String SHEEP_ID = "minecraft:sheep";
    public static final String SNIFFER_ID = "minecraft:sniffer";
    public static final String PARROT_ID = "minecraft:parrot";
    public static final String BEE_ID = "minecraft:bee";
    public static final String CAT_ID = "minecraft:cat";
    public static final String OCELOT_ID = "minecraft:ocelot";
    public static final String CHICKEN_ID = "minecraft:chicken";
    public static final String PANDA_ID = "minecraft:panda";
    public static final String CREEPER_ID = "minecraft:creeper";
    public static final String ENDERMAN_ID = "minecraft:enderman";
    public static final String WOLF_ID = "minecraft:wolf";
    public static final String TNT_ID = "minecraft:tnt";
    public static final String FOX_ID = "minecraft:fox";
    public static final String SLIME_ID = "minecraft:slime";
    public static final String GOAT_ID = "minecraft:goat";
    public static final String FROG_ID = "minecraft:frog";
    public static final String PIGLIN_ID = "minecraft:piglin";
    public static final String ZOMBIE_VILLAGER_ID = "minecraft:zombie_villager";
    public static final String BLAZE_ID = "minecraft:blaze";

    private static final String ALLAY_RANGE_TAG = "MobJarAllayRange";
    private static final String PARROT_RANGE_TAG = "MobJarParrotRange";
    private static final String FOX_RANGE_TAG = "MobJarFoxRange";
    private static final String GOAT_RANGE_TAG = "MobJarGoatRange";
    private static final String FROG_RANGE_TAG = "MobJarFrogRange";
    private static final String BEE_POLLINATION_TICKS_TAG = "MobJarBeePollinationTicks";
    private static final String PIGLIN_BARTER_TICKS_TAG = "MobJarPiglinBarterTicks";
    private static final String PIGLIN_BARTER_COUNT_TAG = "MobJarPiglinBarterCount";
    private static final String ZOMBIE_CURE_TICKS_TAG = "MobJarZombieCureTicks";
    private static final String BLAZE_FUEL_TICKS_TAG = "MobJarBlazeFuelTicks";
    private static final String ESCAPE_TICKS_TAG = "MobJarEscapeTicks";
    private static final String ARMADILLO_COOLDOWN_TAG = "MobJarArmadilloCooldown";
    private static final String ABILITY_COOLDOWN_TAG = "MobJarAbilityCooldown";
    private static final String GROWTH_TICKS_TAG = "MobJarGrowthTicks";
    private static final String LEGACY_ESCAPE_AT_TAG = "MobJarEscapeAt";
    private static final String LEGACY_GROWTH_AT_TAG = "MobJarGrowAt";

    public static final int ALLAY_RANGE_MAX_STEPS = 6;
    public static final int PARROT_RANGE_MAX_STEPS = 4;
    public static final int FOX_RANGE_MAX_STEPS = 6;
    public static final int GOAT_RANGE_MAX_STEPS = 6;
    public static final int FROG_RANGE_MAX_STEPS = 6;

    public static StoredMob capture(LivingEntity entity) {
        return capture(entity, 0L);
    }

    public static StoredMob capture(LivingEntity entity, long preserveEscapeTicks) {
        CompoundTag data = new CompoundTag();
        try {
            entity.saveWithoutId(data);
        } catch (Exception ignored) {
            return StoredMob.EMPTY;
        }

        String entityId = EntityType.getKey(entity.getType()).toString();
        data.putString("id", entityId);

        data.remove("Pos");
        data.remove("Motion");
        data.remove("UUID");
        data.remove("Passengers");
        data.remove("Vehicle");
        data.remove("RootVehicle");
        data.remove("Leash");
        data.remove("FallDistance");
        data.remove("PortalCooldown");
        data.remove("Fire");
        data.remove("HurtTime");
        data.remove("HurtByTimestamp");
        data.remove("DeathTime");
        data.remove(ALLAY_RANGE_TAG);
        data.remove(PARROT_RANGE_TAG);
        data.remove(FOX_RANGE_TAG);
        data.remove(GOAT_RANGE_TAG);
        data.remove(FROG_RANGE_TAG);
        data.remove(BEE_POLLINATION_TICKS_TAG);
        data.remove(PIGLIN_BARTER_TICKS_TAG);
        data.remove(PIGLIN_BARTER_COUNT_TAG);
        data.remove(ZOMBIE_CURE_TICKS_TAG);
        data.remove(BLAZE_FUEL_TICKS_TAG);
        data.remove(ESCAPE_TICKS_TAG);
        data.remove(ARMADILLO_COOLDOWN_TAG);
        data.remove(ABILITY_COOLDOWN_TAG);
        data.remove(GROWTH_TICKS_TAG);
        data.remove(LEGACY_ESCAPE_AT_TAG);
        data.remove(LEGACY_GROWTH_AT_TAG);

        if (entity instanceof WanderingTrader) {
            long escapeTicks = preserveEscapeTicks > 0L
                    ? preserveEscapeTicks
                    : wanderingTraderEscapeTicks();
            data.putLong(ESCAPE_TICKS_TAG, escapeTicks);
        }

        MobVariant variant;
        try {
            variant = MobVariants.resolve(entity, data);
        } catch (Exception ignored) {
            variant = MobVariant.EMPTY;
        }
        return new StoredMob(data, entityId, entity.getCustomName(), variant,
                Math.max(1.0F, entity.getMaxHealth()), entity.isBaby());
    }

    public static StoredMob captureNonLiving(Entity entity) {
        CompoundTag data = new CompoundTag();
        try {
            entity.saveWithoutId(data);
        } catch (Exception ignored) {
            return StoredMob.EMPTY;
        }

        String entityId = EntityType.getKey(entity.getType()).toString();
        data.putString("id", entityId);
        data.remove("Pos");
        data.remove("Motion");
        data.remove("UUID");
        data.remove("Passengers");
        data.remove("Vehicle");
        data.remove("RootVehicle");
        data.remove("Leash");
        data.remove("FallDistance");
        data.remove("PortalCooldown");
        data.remove("Fire");

        return new StoredMob(data, entityId, entity.getCustomName(), MobVariant.EMPTY, 1.0F, false);
    }

    public static Entity createEntity(StoredMob mob, Level level) {
        if (mob == null || mob.isEmpty()) {
            return null;
        }

        Entity entity = null;
        try {
            Optional<Entity> created = EntityType.create(mob.entityData(), level);
            entity = created.orElse(null);
        } catch (Exception ignored) {
        }

        if (entity == null) {
            EntityType<?> type = EntityType.byString(mob.entityId()).orElse(null);
            if (type == null) {
                return null;
            }
            entity = type.create(level);
            if (entity == null) {
                return null;
            }
            try {
                entity.load(mob.entityData());
            } catch (Exception ignored) {
                return null;
            }
        }

        entity.setUUID(UUID.randomUUID());
        entity.setDeltaMovement(Vec3.ZERO);
        return entity;
    }

    public static Entity createDisplayEntity(StoredMob mob, Level level) {
        if (isZombieVillager(mob) && zombieCureTicks(mob) > 0L) {
            CompoundTag data = mob.entityData().copy();
            data.putInt("ConversionTime", (int) Math.min(Integer.MAX_VALUE, zombieCureTicks(mob)));
            mob = new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                    mob.maxHealth(), mob.baby());
        }
        return createEntity(mob, level);
    }

    public static void prepareDisplayEntity(Entity entity) {
        entity.setPos(0.0D, 0.0D, 0.0D);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setNoGravity(true);
        entity.setOnGround(true);
        entity.setCustomNameVisible(false);
        entity.setSilent(true);
        entity.setInvisible(false);
        entity.setYRot(0.0F);
        entity.setXRot(0.0F);
        entity.yRotO = 0.0F;
        entity.xRotO = 0.0F;
        entity.tickCount = 0;
        if (entity instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
            living.setYHeadRot(0.0F);
            living.yHeadRotO = 0.0F;
        }
    }

    public static ReleaseResult release(ServerLevel level, BlockPos origin, StoredMob mob) {
        Entity entity = createEntity(mob, level);
        if (entity == null) {
            return ReleaseResult.FAILED;
        }

        if (entity instanceof Mob mobEntity) {
            mobEntity.setPersistenceRequired();
        }
        entity.setYRot(level.random.nextFloat() * 360.0F);
        if (entity instanceof LivingEntity living) {
            living.setYHeadRot(entity.getYRot());
        }

        if (!findSpace(level, origin, entity)) {
            return ReleaseResult.NO_SPACE;
        }
        if (!level.addFreshEntity(entity)) {
            return ReleaseResult.FAILED;
        }

        level.playSound(null, origin, SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 0.9F,
                1.0F + level.random.nextFloat() * 0.2F);
        return ReleaseResult.SUCCESS;
    }

    private static boolean findSpace(ServerLevel level, BlockPos origin, Entity entity) {
        if (canPlaceAt(level, origin, entity)) {
            return true;
        }
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    if (canPlaceAt(level, origin.offset(dx, dy, dz), entity)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean canPlaceAt(ServerLevel level, BlockPos pos, Entity entity) {
        entity.moveTo(pos.getX() + 0.5D, pos.getY() + 0.001D, pos.getZ() + 0.5D,
                entity.getYRot(), 0.0F);
        return level.noCollision(entity);
    }

    public static Component speciesName(StoredMob mob) {
        EntityType<?> type = EntityType.byString(mob.entityId()).orElse(null);
        if (type != null) {
            return Component.translatable(type.getDescriptionId());
        }
        ResourceLocation id = ResourceLocation.tryParse(mob.entityId());
        return Component.literal(id == null ? mob.entityId() : MobVariants.pretty(id.getPath()));
    }

    public static Component customName(StoredMob mob) {
        return mob.customName() == null ? null : mob.customName().copy();
    }

    public static Component variantName(StoredMob mob) {
        Component override = VariantOverrides.resolve(mob.entityData());
        if (override != null) {
            return override;
        }
        if (mob.variant() == null || mob.variant().isEmpty()) {
            if (isChargedCreeper(mob)) {
                return Component.translatable("mob_jar.variant.creeper.charged");
            }
            return null;
        }
        return mob.variant().displayName();
    }

    public static int comparatorSignal(float maxHealth) {
        if (maxHealth <= 0.0F) {
            return 0;
        }
        int signal = (int) Math.ceil(Math.log(maxHealth + 1.0D) / Math.log(2.0D));
        return Math.clamp(signal, 1, 15);
    }

    public static boolean isWanderingTrader(StoredMob mob) {
        return mob != null && !mob.isEmpty() && WANDERING_TRADER_ID.equals(mob.entityId());
    }

    public static long wanderingTraderEscapeTicks() {
        return Math.max(1L, MJServerConfig.WANDERING_TRADER_ESCAPE_SECONDS.get()) * 20L;
    }

    public static long escapeTicks(StoredMob mob) {
        if (!isWanderingTrader(mob)) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(ESCAPE_TICKS_TAG));
    }

    public static StoredMob withEscapeTicks(StoredMob mob, long ticks) {
        if (mob == null || mob.isEmpty()) {
            return StoredMob.EMPTY;
        }
        CompoundTag data = mob.entityData().copy();
        data.remove(LEGACY_ESCAPE_AT_TAG);
        if (ticks > 0L) {
            data.putLong(ESCAPE_TICKS_TAG, ticks);
        } else {
            data.remove(ESCAPE_TICKS_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static boolean hasEscapeTimer(StoredMob mob) {
        return escapeTicks(mob) > 0L;
    }

    public static long remainingEscapeTicks(StoredMob mob) {
        return escapeTicks(mob);
    }

    public static boolean isAllay(StoredMob mob) {
        return mob != null && !mob.isEmpty() && ALLAY_ID.equals(mob.entityId());
    }

    public static int allayRangeSteps(StoredMob mob) {
        if (!isAllay(mob)) {
            return 0;
        }
        return Math.clamp(mob.entityData().getInt(ALLAY_RANGE_TAG), 0, ALLAY_RANGE_MAX_STEPS);
    }

    public static StoredMob withAllayRangeSteps(StoredMob mob, int steps) {
        if (!isAllay(mob)) {
            return mob;
        }
        int clamped = Math.clamp(steps, 0, ALLAY_RANGE_MAX_STEPS);
        CompoundTag data = mob.entityData().copy();
        if (clamped > 0) {
            data.putInt(ALLAY_RANGE_TAG, clamped);
        } else {
            data.remove(ALLAY_RANGE_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static double allayRangeRadius(StoredMob mob) {
        return 1.0D + allayRangeSteps(mob) * 0.5D;
    }

    public static int allayRangeDiameter(StoredMob mob) {
        return 3 + allayRangeSteps(mob);
    }

    public static boolean isParrot(StoredMob mob) {
        return mob != null && !mob.isEmpty() && PARROT_ID.equals(mob.entityId());
    }

    public static int parrotRangeSteps(StoredMob mob) {
        if (!isParrot(mob)) {
            return 0;
        }
        return Math.clamp(mob.entityData().getInt(PARROT_RANGE_TAG), 0, PARROT_RANGE_MAX_STEPS);
    }

    public static StoredMob withParrotRangeSteps(StoredMob mob, int steps) {
        if (!isParrot(mob)) {
            return mob;
        }
        int clamped = Math.clamp(steps, 0, PARROT_RANGE_MAX_STEPS);
        CompoundTag data = mob.entityData().copy();
        if (clamped > 0) {
            data.putInt(PARROT_RANGE_TAG, clamped);
        } else {
            data.remove(PARROT_RANGE_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static double parrotRangeRadius(StoredMob mob) {
        return 2.0D + parrotRangeSteps(mob) * 0.5D;
    }

    public static int parrotRangeDiameter(StoredMob mob) {
        return 5 + parrotRangeSteps(mob);
    }

    public static boolean isSheep(StoredMob mob) {
        return mob != null && !mob.isEmpty() && SHEEP_ID.equals(mob.entityId());
    }

    public static boolean isSheepSheared(StoredMob mob) {
        return isSheep(mob) && mob.entityData().getBoolean("Sheared");
    }

    public static StoredMob withSheepSheared(StoredMob mob, boolean sheared) {
        if (!isSheep(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        if (sheared) {
            data.putBoolean("Sheared", true);
        } else {
            data.remove("Sheared");
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static int sheepColor(StoredMob mob) {
        return isSheep(mob) ? mob.entityData().getByte("Color") & 0xFF : 0;
    }

    public static StoredMob withSheepColor(StoredMob mob, int colorId) {
        if (!isSheep(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        data.putByte("Color", (byte) (colorId & 15));
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static boolean isBee(StoredMob mob) {
        return mob != null && !mob.isEmpty() && BEE_ID.equals(mob.entityId());
    }

    public static long beePollinationTicks(StoredMob mob) {
        if (!isBee(mob)) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(BEE_POLLINATION_TICKS_TAG));
    }

    public static StoredMob withBeePollinationTicks(StoredMob mob, long ticks) {
        if (!isBee(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        if (ticks > 0L) {
            data.putLong(BEE_POLLINATION_TICKS_TAG, ticks);
        } else {
            data.remove(BEE_POLLINATION_TICKS_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static boolean isArmadillo(StoredMob mob) {
        return mob != null && !mob.isEmpty() && ARMADILLO_ID.equals(mob.entityId());
    }

    public static boolean isCat(StoredMob mob) {
        return mob != null && !mob.isEmpty() && CAT_ID.equals(mob.entityId());
    }

    public static boolean isOcelot(StoredMob mob) {
        return mob != null && !mob.isEmpty() && OCELOT_ID.equals(mob.entityId());
    }

    public static boolean isTamedCat(StoredMob mob) {
        return isCat(mob)
                && (mob.entityData().getBoolean("Tame") || mob.entityData().hasUUID("Owner"));
    }

    public static boolean isCreeper(StoredMob mob) {
        return mob != null && !mob.isEmpty() && CREEPER_ID.equals(mob.entityId());
    }

    public static boolean isTnt(StoredMob mob) {
        return mob != null && !mob.isEmpty() && TNT_ID.equals(mob.entityId());
    }

    public static boolean isChargedCreeper(StoredMob mob) {
        return isCreeper(mob) && mob.entityData().getBoolean("powered");
    }

    public static boolean isEnderman(StoredMob mob) {
        return mob != null && !mob.isEmpty() && ENDERMAN_ID.equals(mob.entityId());
    }

    public static boolean isWolf(StoredMob mob) {
        return mob != null && !mob.isEmpty() && WOLF_ID.equals(mob.entityId());
    }

    public static boolean isWeakPanda(StoredMob mob) {
        if (mob == null || mob.isEmpty() || !PANDA_ID.equals(mob.entityId())) {
            return false;
        }
        return "weak".equals(mob.entityData().getString("MainGene"))
                && "weak".equals(mob.entityData().getString("HiddenGene"));
    }

    public static long armadilloCooldownUntil(StoredMob mob) {
        if (!isArmadillo(mob)) {
            return 0L;
        }
        return mob.entityData().getLong(ARMADILLO_COOLDOWN_TAG);
    }

    public static long remainingArmadilloCooldown(StoredMob mob, long gameTime) {
        long until = armadilloCooldownUntil(mob);
        return until <= 0L ? 0L : Math.max(0L, until - gameTime);
    }

    public static String formatTicks(long ticks) {
        long totalSeconds = (Math.max(0L, ticks) + 19L) / 20L;
        return String.format("%d:%02d", totalSeconds / 60L, totalSeconds % 60L);
    }

    public static StoredMob withArmadilloCooldown(StoredMob mob, long cooldownUntil) {
        if (mob == null || mob.isEmpty()) {
            return StoredMob.EMPTY;
        }
        CompoundTag data = mob.entityData().copy();
        if (cooldownUntil > 0L) {
            data.putLong(ARMADILLO_COOLDOWN_TAG, cooldownUntil);
        } else {
            data.remove(ARMADILLO_COOLDOWN_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static long cooldownReductionFloorTicks() {
        return Math.max(0, MJServerConfig.COOLDOWN_REDUCTION_MIN_SECONDS.get()) * 20L;
    }

    public static StoredMob reduceArmadilloCooldown(StoredMob mob, long gameTime, double fraction) {
        long until = armadilloCooldownUntil(mob);
        if (until <= gameTime) {
            return withArmadilloCooldown(mob, 0L);
        }
        long remaining = until - gameTime;
        long floor = cooldownReductionFloorTicks();
        if (remaining <= floor) {
            return mob;
        }
        double clamped = Math.clamp(fraction, 0.0D, 1.0D);
        long newRemaining = Math.max(floor, (long) Math.ceil(remaining * (1.0D - clamped)));
        return withArmadilloCooldown(mob, newRemaining <= 0L ? 0L : gameTime + newRemaining);
    }

    public static long abilityCooldownUntil(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return 0L;
        }
        return mob.entityData().getLong(ABILITY_COOLDOWN_TAG);
    }

    public static long remainingAbilityCooldown(StoredMob mob, long gameTime) {
        long until = abilityCooldownUntil(mob);
        return until <= 0L ? 0L : Math.max(0L, until - gameTime);
    }

    public static StoredMob withAbilityCooldown(StoredMob mob, long cooldownUntil) {
        if (mob == null || mob.isEmpty()) {
            return StoredMob.EMPTY;
        }
        CompoundTag data = mob.entityData().copy();
        if (cooldownUntil > 0L) {
            data.putLong(ABILITY_COOLDOWN_TAG, cooldownUntil);
        } else {
            data.remove(ABILITY_COOLDOWN_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static StoredMob reduceAbilityCooldown(StoredMob mob, long gameTime, double fraction) {
        long until = abilityCooldownUntil(mob);
        if (until <= gameTime) {
            return withAbilityCooldown(mob, 0L);
        }
        long remaining = until - gameTime;
        long floor = cooldownReductionFloorTicks();
        if (remaining <= floor) {
            return mob;
        }
        double clamped = Math.clamp(fraction, 0.0D, 1.0D);
        long newRemaining = Math.max(floor, (long) Math.ceil(remaining * (1.0D - clamped)));
        return withAbilityCooldown(mob, newRemaining <= 0L ? 0L : gameTime + newRemaining);
    }

    public static StoredMob withGrowthTimer(StoredMob mob, long ticks) {
        if (mob == null || mob.isEmpty()) {
            return StoredMob.EMPTY;
        }
        CompoundTag data = mob.entityData().copy();
        data.remove(LEGACY_GROWTH_AT_TAG);
        if (ticks > 0L) {
            data.putLong(GROWTH_TICKS_TAG, ticks);
        } else {
            data.remove(GROWTH_TICKS_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static long growthTicks(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(GROWTH_TICKS_TAG));
    }

    public static boolean hasGrowthTimer(StoredMob mob) {
        return growthTicks(mob) > 0L;
    }

    public static long remainingGrowthTicks(StoredMob mob) {
        return growthTicks(mob);
    }

    public static StoredMob tickTimers(StoredMob mob, long ticks) {
        if (mob == null || mob.isEmpty() || ticks <= 0L) {
            return mob;
        }

        StoredMob result = mob;
        long growth = growthTicks(result);
        if (growth > 0L) {
            long left = growth - ticks;
            result = left <= 0L ? growUp(result) : withGrowthTimer(result, left);
        }

        long escape = escapeTicks(result);
        if (escape > 0L) {
            long left = escape - ticks;
            result = left <= 0L ? StoredMob.EMPTY : withEscapeTicks(result, left);
        }
        return result;
    }

    public static StoredMob migrateLegacyTimers(StoredMob mob, long gameTime) {
        if (mob == null || mob.isEmpty()) {
            return mob;
        }
        CompoundTag data = mob.entityData();
        boolean hasLegacyEscape = !data.contains(ESCAPE_TICKS_TAG) && data.contains(LEGACY_ESCAPE_AT_TAG);
        boolean hasLegacyGrowth = !data.contains(GROWTH_TICKS_TAG) && data.contains(LEGACY_GROWTH_AT_TAG);
        if (!hasLegacyEscape && !hasLegacyGrowth) {
            return mob;
        }

        CompoundTag copy = data.copy();
        if (hasLegacyEscape) {
            long remaining = Math.max(1L, copy.getLong(LEGACY_ESCAPE_AT_TAG) - gameTime);
            copy.putLong(ESCAPE_TICKS_TAG, remaining);
            copy.remove(LEGACY_ESCAPE_AT_TAG);
        }
        if (hasLegacyGrowth) {
            long remaining = Math.max(1L, copy.getLong(LEGACY_GROWTH_AT_TAG) - gameTime);
            copy.putLong(GROWTH_TICKS_TAG, remaining);
            copy.remove(LEGACY_GROWTH_AT_TAG);
        }
        return new StoredMob(copy, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static StoredMob growUp(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return StoredMob.EMPTY;
        }
        CompoundTag data = mob.entityData().copy();
        data.remove(GROWTH_TICKS_TAG);
        data.remove(LEGACY_GROWTH_AT_TAG);
        data.putInt("Age", 0);
        data.remove("ForcedAge");
        if (data.contains("IsBaby")) {
            data.putBoolean("IsBaby", false);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), false);
    }

    private static int rangeSteps(StoredMob mob, String entityId, String tag, int maxSteps) {
        if (mob == null || mob.isEmpty() || !entityId.equals(mob.entityId())) {
            return 0;
        }
        return Math.clamp(maxSteps, 0, mob.entityData().getInt(tag));
    }

    private static StoredMob withRangeSteps(StoredMob mob, String entityId, String tag,
            int maxSteps, int steps) {
        if (mob == null || mob.isEmpty() || !entityId.equals(mob.entityId())) {
            return mob;
        }
        int clamped = Math.clamp(maxSteps, 0, steps);
        CompoundTag data = mob.entityData().copy();
        if (clamped > 0) {
            data.putInt(tag, clamped);
        } else {
            data.remove(tag);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    private static double rangeRadius(StoredMob mob, String entityId, String tag, int maxSteps) {
        return 1.0D + rangeSteps(mob, entityId, tag, maxSteps) * 0.5D;
    }

    private static int rangeDiameter(StoredMob mob, String entityId, String tag, int maxSteps) {
        return 3 + rangeSteps(mob, entityId, tag, maxSteps);
    }

    public static boolean isFox(StoredMob mob) {
        return mob != null && !mob.isEmpty() && FOX_ID.equals(mob.entityId());
    }

    public static int foxRangeSteps(StoredMob mob) {
        return rangeSteps(mob, FOX_ID, FOX_RANGE_TAG, FOX_RANGE_MAX_STEPS);
    }

    public static StoredMob withFoxRangeSteps(StoredMob mob, int steps) {
        return withRangeSteps(mob, FOX_ID, FOX_RANGE_TAG, FOX_RANGE_MAX_STEPS, steps);
    }

    public static double foxRangeRadius(StoredMob mob) {
        return rangeRadius(mob, FOX_ID, FOX_RANGE_TAG, FOX_RANGE_MAX_STEPS);
    }

    public static int foxRangeDiameter(StoredMob mob) {
        return rangeDiameter(mob, FOX_ID, FOX_RANGE_TAG, FOX_RANGE_MAX_STEPS);
    }

    public static boolean isSlime(StoredMob mob) {
        return mob != null && !mob.isEmpty() && SLIME_ID.equals(mob.entityId());
    }

    public static boolean isGoat(StoredMob mob) {
        return mob != null && !mob.isEmpty() && GOAT_ID.equals(mob.entityId());
    }

    public static int goatRangeSteps(StoredMob mob) {
        return rangeSteps(mob, GOAT_ID, GOAT_RANGE_TAG, GOAT_RANGE_MAX_STEPS);
    }

    public static StoredMob withGoatRangeSteps(StoredMob mob, int steps) {
        return withRangeSteps(mob, GOAT_ID, GOAT_RANGE_TAG, GOAT_RANGE_MAX_STEPS, steps);
    }

    public static double goatRangeRadius(StoredMob mob) {
        return rangeRadius(mob, GOAT_ID, GOAT_RANGE_TAG, GOAT_RANGE_MAX_STEPS);
    }

    public static int goatRangeDiameter(StoredMob mob) {
        return rangeDiameter(mob, GOAT_ID, GOAT_RANGE_TAG, GOAT_RANGE_MAX_STEPS);
    }

    public static int goatHornCount(StoredMob mob) {
        if (!isGoat(mob)) {
            return 0;
        }
        int count = 0;
        if (mob.entityData().getBoolean("HasLeftHorn")) {
            count++;
        }
        if (mob.entityData().getBoolean("HasRightHorn")) {
            count++;
        }
        return count;
    }

    public static boolean isFrog(StoredMob mob) {
        return mob != null && !mob.isEmpty() && FROG_ID.equals(mob.entityId());
    }

    public static int frogRangeSteps(StoredMob mob) {
        return rangeSteps(mob, FROG_ID, FROG_RANGE_TAG, FROG_RANGE_MAX_STEPS);
    }

    public static StoredMob withFrogRangeSteps(StoredMob mob, int steps) {
        return withRangeSteps(mob, FROG_ID, FROG_RANGE_TAG, FROG_RANGE_MAX_STEPS, steps);
    }

    public static double frogRangeRadius(StoredMob mob) {
        return rangeRadius(mob, FROG_ID, FROG_RANGE_TAG, FROG_RANGE_MAX_STEPS);
    }

    public static int frogRangeDiameter(StoredMob mob) {
        return rangeDiameter(mob, FROG_ID, FROG_RANGE_TAG, FROG_RANGE_MAX_STEPS);
    }

    public static boolean isPiglin(StoredMob mob) {
        return mob != null && !mob.isEmpty() && PIGLIN_ID.equals(mob.entityId());
    }

    public static long piglinBarterTicks(StoredMob mob) {
        if (!isPiglin(mob)) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(PIGLIN_BARTER_TICKS_TAG));
    }

    public static int piglinBarterCount(StoredMob mob) {
        if (!isPiglin(mob)) {
            return 0;
        }
        return Math.max(0, mob.entityData().getInt(PIGLIN_BARTER_COUNT_TAG));
    }

    public static StoredMob withPiglinBarter(StoredMob mob, long ticks, int count) {
        if (!isPiglin(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        if (ticks > 0L) {
            data.putLong(PIGLIN_BARTER_TICKS_TAG, ticks);
        } else {
            data.remove(PIGLIN_BARTER_TICKS_TAG);
        }
        if (count > 0) {
            data.putInt(PIGLIN_BARTER_COUNT_TAG, count);
        } else {
            data.remove(PIGLIN_BARTER_COUNT_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static boolean isZombieVillager(StoredMob mob) {
        return mob != null && !mob.isEmpty() && ZOMBIE_VILLAGER_ID.equals(mob.entityId());
    }

    public static long zombieCureTicks(StoredMob mob) {
        if (!isZombieVillager(mob)) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(ZOMBIE_CURE_TICKS_TAG));
    }

    public static StoredMob withZombieCureTicks(StoredMob mob, long ticks) {
        if (!isZombieVillager(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        if (ticks > 0L) {
            data.putLong(ZOMBIE_CURE_TICKS_TAG, ticks);
        } else {
            data.remove(ZOMBIE_CURE_TICKS_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static StoredMob curedVillager(StoredMob mob) {
        if (!isZombieVillager(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        data.putString("id", VILLAGER_ID);
        data.remove("ConversionTime");
        data.remove("ConversionPlayer");
        data.remove("Offers");
        data.remove("Xp");
        data.remove("CanBreakDoors");
        data.remove("DrownedConversionTime");
        data.remove("InWaterTime");

        CompoundTag villagerData = data.contains("VillagerData", 10)
                ? data.getCompound("VillagerData").copy()
                : new CompoundTag();
        villagerData.putString("profession", "minecraft:none");
        villagerData.putInt("level", 1);
        if (!villagerData.contains("type")) {
            villagerData.putString("type", "minecraft:plains");
        }
        data.put("VillagerData", villagerData);

        return new StoredMob(data, VILLAGER_ID, mob.customName(), MobVariant.EMPTY,
                20.0F, mob.baby());
    }

    public static StoredMob convertTo(StoredMob mob, EntityType<?> resultType, Level level) {
        return convertTo(mob, resultType, level, null, null, null);
    }

    public static StoredMob convertTo(StoredMob mob, EntityType<?> resultType, Level level,
            CompoundTag outputData, Component outputName, MobVariant outputVariant) {
        if (mob == null || mob.isEmpty() || resultType == null) {
            return mob;
        }
        String resultId = BuiltInRegistries.ENTITY_TYPE.getKey(resultType).toString();
        StoredMob base = VILLAGER_ID.equals(resultId) && isZombieVillager(mob)
                ? curedVillager(mob)
                : mob;

        CompoundTag data = base.entityData().copy();
        data.putString("id", resultId);
        data.remove("ConversionTime");
        data.remove("ConversionPlayer");
        data.remove("Offers");
        data.remove("Xp");
        data.remove("CanBreakDoors");
        data.remove("DrownedConversionTime");
        data.remove("InWaterTime");
        if (outputData != null) {
            data.merge(outputData.copy());
            data.putString("id", resultId);
        }
        if (outputName != null) {
            data.putString("CustomName", Component.Serializer.toJson(outputName, level.registryAccess()));
        }
        if (outputVariant != null) {
            MobVariants.applyToTag(outputVariant, data);
        }

        float maxHealth = 20.0F;
        Entity entity = resultType.create(level);
        if (entity instanceof LivingEntity living) {
            maxHealth = living.getMaxHealth();
        }
        boolean baby = data.contains("Age") ? data.getInt("Age") < 0 : base.baby();
        Component name = outputName != null ? outputName : base.customName();
        MobVariant variant = outputVariant != null ? outputVariant : base.variant();
        return new StoredMob(data, resultId, name, variant, maxHealth, baby);
    }

    public static boolean isBlaze(StoredMob mob) {
        return mob != null && !mob.isEmpty() && BLAZE_ID.equals(mob.entityId());
    }

    public static long blazeFuelTicks(StoredMob mob) {
        if (!isBlaze(mob)) {
            return 0L;
        }
        return Math.max(0L, mob.entityData().getLong(BLAZE_FUEL_TICKS_TAG));
    }

    public static StoredMob withBlazeFuelTicks(StoredMob mob, long ticks) {
        if (!isBlaze(mob)) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        if (ticks > 0L) {
            data.putLong(BLAZE_FUEL_TICKS_TAG, ticks);
        } else {
            data.remove(BLAZE_FUEL_TICKS_TAG);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public enum ReleaseResult {
        SUCCESS,
        NO_SPACE,
        FAILED
    }
}
