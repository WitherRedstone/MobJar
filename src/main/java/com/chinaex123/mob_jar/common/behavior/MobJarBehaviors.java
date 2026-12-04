package com.chinaex123.mob_jar.common.behavior;

import com.chinaex123.mob_jar.block.MobConversionJarBlock;
import com.chinaex123.mob_jar.common.behavior.mob.*;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MobJarBehaviors {

    private static final Map<String, MobJarBehavior> BEHAVIORS = new LinkedHashMap<>();
    private static final MobJarBehavior DEFAULT = new MobJarBehavior() {
    };
    private static final MobJarBehavior CONVERSION = new MobConversionJarBehavior();

    static {
        register(MobData.ALLAY_ID, new AllayJarBehavior());
        register(MobData.ARMADILLO_ID, new ArmadilloJarBehavior());
        register(MobData.WANDERING_TRADER_ID, new WanderingTraderJarBehavior());
        register(MobData.VILLAGER_ID, new VillagerJarBehavior());
        register(MobData.BAT_ID, new BatJarBehavior());
        register(MobData.RABBIT_ID, new RabbitJarBehavior());
        register(MobData.DOLPHIN_ID, new DolphinJarBehavior());
        register(MobData.AXOLOTL_ID, new AxolotlJarBehavior());
        register(MobData.SNOW_GOLEM_ID, new SnowGolemJarBehavior());
        register(MobData.PUFFERFISH_ID, new PufferfishJarBehavior());
        register(MobData.COW_ID, new CowJarBehavior(false));
        register(MobData.MOOSHROOM_ID, new CowJarBehavior(true));
        register(MobData.SQUID_ID, new SquidJarBehavior(false));
        register(MobData.GLOW_SQUID_ID, new SquidJarBehavior(true));
        register(MobData.TURTLE_ID, new TurtleJarBehavior());
        register(MobData.SHEEP_ID, new SheepJarBehavior());
        register(MobData.SNIFFER_ID, new SnifferJarBehavior());
        register(MobData.PARROT_ID, new ParrotJarBehavior());
        register(MobData.BEE_ID, new BeeJarBehavior());
        register(MobData.CAT_ID, new CatJarBehavior(false));
        register(MobData.OCELOT_ID, new CatJarBehavior(true));
        register(MobData.CHICKEN_ID, new ChickenJarBehavior());
        register(MobData.PANDA_ID, new PandaJarBehavior());
        register(MobData.ENDERMAN_ID, new EndermanJarBehavior());
        register(MobData.WOLF_ID, new WolfJarBehavior());
        register(MobData.FOX_ID, new FoxJarBehavior());
        register(MobData.SLIME_ID, new SlimeJarBehavior());
        register(MobData.GOAT_ID, new GoatJarBehavior());
        register(MobData.FROG_ID, new FrogJarBehavior());
        register(MobData.PIGLIN_ID, new PiglinJarBehavior());
        register(MobData.BLAZE_ID, new BlazeJarBehavior());
    }

    private MobJarBehaviors() {
    }

    public static void init() {
    }

    public static void register(String entityId, MobJarBehavior behavior) {
        if (entityId == null || entityId.isBlank() || behavior == null) {
            return;
        }
        BEHAVIORS.put(entityId, behavior);
    }

    public static MobJarBehavior get(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return DEFAULT;
        }
        return BEHAVIORS.getOrDefault(mob.entityId(), DEFAULT);
    }

    public static MobJarBehavior get(MobJarContext context) {
        if (context == null || context.jar() == null || context.mob().isEmpty()) {
            return DEFAULT;
        }
        if (context.jar().getBlockState().getBlock() instanceof MobConversionJarBlock) {
            return CONVERSION;
        }
        return get(context.mob());
    }
}

