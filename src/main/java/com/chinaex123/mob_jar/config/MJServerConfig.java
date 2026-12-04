package com.chinaex123.mob_jar.config;

import java.util.List;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class MJServerConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue DROP_WORKSTATION_ON_BREAK;

    public static final ModConfigSpec.IntValue WANDERING_TRADER_ESCAPE_SECONDS;

    public static final ModConfigSpec.BooleanValue ALLAY_ENABLED;
    public static final ModConfigSpec.EnumValue<Direction> ALLAY_DIRECTION;

    public static final ModConfigSpec.BooleanValue ARMADILLO_ENABLED;
    public static final ModConfigSpec.IntValue ARMADILLO_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ARMADILLO_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue COW_ENABLED;

    public static final ModConfigSpec.BooleanValue SQUID_ENABLED;
    public static final ModConfigSpec.DoubleValue SQUID_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue TURTLE_ENABLED;
    public static final ModConfigSpec.DoubleValue TURTLE_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue SHEEP_ENABLED;
    public static final ModConfigSpec.IntValue SHEEP_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue SHEEP_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue SNIFFER_ENABLED;
    public static final ModConfigSpec.IntValue SNIFFER_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue SNIFFER_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue PARROT_ENABLED;

    public static final ModConfigSpec.BooleanValue BEE_ENABLED;
    public static final ModConfigSpec.IntValue BEE_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue BEE_FEED_REDUCTION;
    public static final ModConfigSpec.IntValue BEE_POLLINATION_MAX_SECONDS;
    public static final ModConfigSpec.IntValue BEE_RANGE1_XZ;
    public static final ModConfigSpec.IntValue BEE_RANGE1_Y;
    public static final ModConfigSpec.IntValue BEE_RANGE2_XZ;
    public static final ModConfigSpec.IntValue BEE_RANGE2_Y;
    public static final ModConfigSpec.IntValue BEE_RANGE3_XZ;
    public static final ModConfigSpec.IntValue BEE_RANGE3_Y;
    public static final ModConfigSpec.IntValue BEE_RANGE4_XZ;
    public static final ModConfigSpec.IntValue BEE_RANGE4_Y;

    public static final ModConfigSpec.BooleanValue CAT_ENABLED;
    public static final ModConfigSpec.IntValue CAT_SCARE_RANGE_XZ;
    public static final ModConfigSpec.IntValue CAT_SCARE_RANGE_Y;

    public static final ModConfigSpec.BooleanValue WOLF_ENABLED;
    public static final ModConfigSpec.IntValue WOLF_SCARE_RANGE_XZ;
    public static final ModConfigSpec.IntValue WOLF_SCARE_RANGE_Y;

    public static final ModConfigSpec.IntValue CREEPER_CHARGE_TICKS;
    public static final ModConfigSpec.IntValue CREEPER_MAX_DISTANCE;
    public static final ModConfigSpec.BooleanValue CREEPER_LOOP_CHARGE;

    public static final ModConfigSpec.IntValue TNT_CHARGE_TICKS;
    public static final ModConfigSpec.IntValue TNT_MAX_DISTANCE;
    public static final ModConfigSpec.BooleanValue TNT_LOOP_CHARGE;
    public static final ModConfigSpec.BooleanValue TNT_THROW_WITH_JAR;
    public static final ModConfigSpec.BooleanValue TNT_EXPLODE_ON_LANDING_WITHOUT_JAR;

    public static final ModConfigSpec.BooleanValue CHICKEN_ENABLED;
    public static final ModConfigSpec.IntValue CHICKEN_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue CHICKEN_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue PANDA_ENABLED;
    public static final ModConfigSpec.IntValue PANDA_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue PANDA_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue FOX_ENABLED;
    public static final ModConfigSpec.IntValue FOX_COLLECT_INTERVAL_TICKS;
    public static final ModConfigSpec.DoubleValue FOX_FOOD_DROP_CHANCE;
    public static final ModConfigSpec.EnumValue<Direction> FOX_DIRECTION;

    public static final ModConfigSpec.BooleanValue SLIME_ENABLED;
    public static final ModConfigSpec.IntValue SLIME_COOLDOWN_SECONDS;

    public static final ModConfigSpec.BooleanValue GOAT_ENABLED;
    public static final ModConfigSpec.IntValue GOAT_BREAK_INTERVAL_TICKS;
    public static final ModConfigSpec.DoubleValue GOAT_HORN_DROP_CHANCE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> GOAT_BLOCK_WHITELIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> GOAT_BLOCK_BLACKLIST;

    public static final ModConfigSpec.BooleanValue FROG_ENABLED;
    public static final ModConfigSpec.IntValue FROG_COLLECT_INTERVAL_TICKS;
    public static final ModConfigSpec.EnumValue<Direction> FROG_DIRECTION;

    public static final ModConfigSpec.BooleanValue PIGLIN_ENABLED;
    public static final ModConfigSpec.EnumValue<Direction> PIGLIN_DIRECTION;

    public static final ModConfigSpec.BooleanValue ZOMBIE_VILLAGER_ENABLED;
    public static final ModConfigSpec.IntValue ZOMBIE_VILLAGER_CURE_SECONDS;

    public static final ModConfigSpec.BooleanValue BLAZE_ENABLED;
    public static final ModConfigSpec.IntValue BLAZE_MAX_SECONDS;

    public static final ModConfigSpec.BooleanValue ENDERMAN_ENABLED;
    public static final ModConfigSpec.IntValue ENDERMAN_COOLDOWN_SECONDS;
    public static final ModConfigSpec.DoubleValue ENDERMAN_FEED_REDUCTION;

    public static final ModConfigSpec.BooleanValue BAT_ENABLED;
    public static final ModConfigSpec.BooleanValue RABBIT_ENABLED;
    public static final ModConfigSpec.DoubleValue RABBIT_FEED_REDUCTION;
    public static final ModConfigSpec.BooleanValue DOLPHIN_ENABLED;
    public static final ModConfigSpec.BooleanValue AXOLOTL_ENABLED;
    public static final ModConfigSpec.DoubleValue AXOLOTL_FEED_REDUCTION;
    public static final ModConfigSpec.BooleanValue SNOW_GOLEM_ENABLED;
    public static final ModConfigSpec.BooleanValue PUFFERFISH_ENABLED;

    public static final ModConfigSpec.IntValue COOLDOWN_REDUCTION_MIN_SECONDS;

    public static final ModConfigSpec.IntValue GROWTH_TIME_SECONDS;
    public static final ModConfigSpec.BooleanValue GROWTH_ONLY_FRIENDLY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("生物罐").push("Mob Jar");

        builder.comment("通用配置").push("Common Config");

        builder.comment("冷却缩减设置").push("Cooldown Reduction Min Seconds");
        COOLDOWN_REDUCTION_MIN_SECONDS = builder
                .comment("右键喂食缩短冷却时，剩余冷却最低保留的秒数；低于或等于此值后不再缩短。")
                .comment("Minimum remaining cooldown in seconds when feeding to shorten a cooldown. Feeding is rejected at or below this value.")
                .defineInRange("minSeconds", 10, 0, 86400);
        builder.pop();

        builder.pop();

        builder.comment("村民罐设置").push("Villager Jar");
        DROP_WORKSTATION_ON_BREAK = builder
                .comment("破坏装有村民和工作站点的罐子时是否掉落工作站。")
                .comment("Whether breaking a jar containing a villager and a workstation drops the workstation.")
                .define("dropWorkstationOnBreak", false);
        builder.pop();

        builder.comment("流浪商人罐设置").push("Wandering Trader Jar");
        WANDERING_TRADER_ESCAPE_SECONDS = builder
                .comment("流浪商人被装进罐子后，经过多少秒从罐子里逃走。")
                .comment("Seconds before a captured wandering trader escapes from the jar.")
                .defineInRange("escapeSeconds", 600, 1, 86400);
        builder.pop();

        builder.comment("悦灵罐设置").push("Allay Jar");
        ALLAY_ENABLED = builder
                .comment("罐内悦灵是否会把附近同类物品收集到相邻容器。")
                .comment("Whether an allay in a jar can collect matching items into a nearby container.")
                .define("enabled", true);
        ALLAY_DIRECTION = builder
                .comment("悦灵投放物品的目标容器方向，默认 up。")
                .comment("Direction of the container that the allay deposits items into. Default: up.")
                .defineEnum("direction", Direction.UP);
        builder.pop();

        builder.comment("犰狳罐设置").push("Armedadillo Jar");
        ARMADILLO_ENABLED = builder
                .comment("罐内犰狳被刷子刷时是否产出犰狳鳞甲。")
                .comment("Whether brushing an armadillo in a jar produces an armadillo scute.")
                .define("enabled", true);
        ARMADILLO_COOLDOWN_SECONDS = builder
                .comment("刷取后冷却时间（秒）。")
                .comment("Cooldown in seconds after brushing an armadillo in a jar.")
                .defineInRange("cooldownSeconds", 600, 1, 86400);
        ARMADILLO_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_armadillo 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining scute cooldown removed by feeding an item in #mob_jar:cdr_armadillo.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("蝙蝠罐设置").push("Bat Jar");
        BAT_ENABLED = builder
                .comment("罐内蝙蝠是否可以在空手右键时给予夜视效果。")
                .comment("Whether a bat in a jar grants night vision on an empty-hand right-click.")
                .define("enabled", true);
        builder.pop();

        builder.comment("兔子罐设置").push("Rabbit Jar");
        RABBIT_ENABLED = builder
                .comment("罐内兔子是否可以在空手右键时给予跳跃提升效果。")
                .comment("Whether a rabbit in a jar grants jump boost on an empty-hand right-click.")
                .define("enabled", true);
        RABBIT_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_rabbit 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining cooldown removed by feeding an item in #mob_jar:cdr_rabbit.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("海豚罐设置").push("Dolphin Jar");
        DOLPHIN_ENABLED = builder
                .comment("罐内海豚是否可以在空手右键时给予海豚的恩惠效果。")
                .comment("Whether a dolphin in a jar grants dolphin's grace on an empty-hand right-click.")
                .define("enabled", true);
        builder.pop();

        builder.comment("美西螈罐设置").push("Axolotl Jar");
        AXOLOTL_ENABLED = builder
                .comment("罐内美西螈是否可以在空手右键时给予水下呼吸效果。")
                .comment("Whether an axolotl in a jar grants water breathing on an empty-hand right-click.")
                .define("enabled", true);
        AXOLOTL_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_axolotl 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining cooldown removed by feeding an item in #mob_jar:cdr_axolotl.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("雪傀儡罐设置").push("Snow Golem Jar");
        SNOW_GOLEM_ENABLED = builder
                .comment("罐内雪傀儡是否可以在空手右键时给予雪球。")
                .comment("Whether a snow golem in a jar gives snowballs on an empty-hand right-click.")
                .define("enabled", true);
        builder.pop();

        builder.comment("河豚罐设置").push("Pufferfish Jar");
        PUFFERFISH_ENABLED = builder
                .comment("放置的河豚罐是否会对周围半径 3 格范围内的生物施加中毒。")
                .comment("Whether a placed pufferfish jar poisons living entities within a radius of 3 blocks.")
                .define("enabled", true);
        builder.pop();

        builder.comment("牛与哞菇罐设置").push("Cow Jar");
        COW_ENABLED = builder
                .comment("罐内的牛或哞菇是否可以用空桶挤奶，哞菇是否可以用碗获得蘑菇煲。")
                .comment("Whether a cow or mooshroom in a jar can be milked with an empty bucket, and whether a mooshroom can fill a bowl with mushroom stew.")
                .define("enabled", true);
        builder.pop();

        builder.comment("鱿鱼罐设置").push("Squid Jar");
        SQUID_ENABLED = builder
                .comment("罐内的鱿鱼或发光鱿鱼是否可以在空手右键时产出墨囊。")
                .comment("Whether a squid or glow squid in a jar gives an ink sac on an empty-hand right-click.")
                .define("enabled", true);
        SQUID_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_squid 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining ink cooldown removed by feeding an item in #mob_jar:cdr_squid.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("海龟罐设置").push("Turtle Jar");
        TURTLE_ENABLED = builder
                .comment("罐内的海龟是否可以在空手右键时产出海龟鳞甲。")
                .comment("Whether a turtle in a jar gives a turtle scute on an empty-hand right-click.")
                .define("enabled", true);
        TURTLE_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_turtle 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining scute cooldown removed by feeding an item in #mob_jar:cdr_turtle.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("羊罐设置").push("Sheep Jar");
        SHEEP_ENABLED = builder
                .comment("罐内的羊是否可以用剪刀剪羊毛，并在冷却后重新长毛。")
                .comment("Whether a sheep in a jar can be sheared and regrows its wool after the cooldown.")
                .define("enabled", true);
        SHEEP_COOLDOWN_SECONDS = builder
                .comment("剪羊毛后的冷却时间（秒）。")
                .comment("Cooldown in seconds after shearing a sheep in a jar.")
                .defineInRange("cooldownSeconds", 480, 1, 86400);
        SHEEP_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_sheep 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining shearing cooldown removed by feeding an item in #mob_jar:cdr_sheep.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("嗅探兽罐设置").push("Sniffer Jar");
        SNIFFER_ENABLED = builder
                .comment("罐内的嗅探兽是否可以在空手右键时挖掘一个嗅探物品。")
                .comment("Whether a sniffer in a jar can dig up a sniffer loot item on an empty-hand right-click.")
                .define("enabled", true);
        SNIFFER_COOLDOWN_SECONDS = builder
                .comment("嗅探兽挖掘后的冷却时间（秒）。")
                .comment("Cooldown in seconds after a sniffer digs in a jar.")
                .defineInRange("cooldownSeconds", 300, 1, 86400);
        SNIFFER_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_sniffer 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining digging cooldown removed by feeding an item in #mob_jar:cdr_sniffer.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("鹦鹉罐设置").push("Parrot Jar");
        PARROT_ENABLED = builder
                .comment("放置的鹦鹉罐是否主动探测周围敌对生物并发出提示。")
                .comment("Whether a placed parrot jar actively detects nearby hostile mobs and alerts players.")
                .define("enabled", true);
        builder.pop();

        builder.comment("蜜蜂罐设置").push("Bee Jar");
        BEE_ENABLED = builder
                .comment("罐内蜜蜂是否可以用空手/玻璃瓶产出蜜脾/蜂蜜瓶，并可喂食蜂蜜或蜜脾启动授粉加速。")
                .comment("Whether a bee in a jar can produce honeycomb/honey bottles and pollinate crops after being fed honey or honeycomb.")
                .define("enabled", true);
        BEE_COOLDOWN_SECONDS = builder
                .comment("蜜蜂产出蜜脾或蜂蜜瓶后的冷却时间（秒）。")
                .comment("Cooldown in seconds after a bee produces honeycomb or a honey bottle.")
                .defineInRange("cooldownSeconds", 600, 1, 86400);
        BEE_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_bee 中的物品时，缩短剩余蜂蜜冷却的比例。")
                .comment("Fraction of the remaining honey cooldown removed by feeding an item in #mob_jar:cdr_bee.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        BEE_POLLINATION_MAX_SECONDS = builder
                .comment("授粉加速的持续时间上限（秒）。")
                .comment("Maximum pollination boost duration in seconds.")
                .defineInRange("pollinationMaxSeconds", 600, 1, 86400);
        builder.comment("授粉范围按剩余时间分档。").push("pollination_ranges");
        BEE_RANGE1_XZ = builder
                .comment("1 分钟档的 XZ 半径，默认 1（3x3）。")
                .comment("XZ radius for the 1-minute tier. Default: 1 (3x3).")
                .defineInRange("range1XZ", 1, 0, 16);
        BEE_RANGE1_Y = builder
                .comment("1 分钟档的 Y 半径，默认 1（3 格高）。")
                .comment("Y radius for the 1-minute tier. Default: 1 (3 blocks tall).")
                .defineInRange("range1Y", 1, 0, 16);
        BEE_RANGE2_XZ = builder
                .comment("3 分钟档的 XZ 半径，默认 2（5x5）。")
                .comment("XZ radius for the 3-minute tier. Default: 2 (5x5).")
                .defineInRange("range2XZ", 2, 0, 16);
        BEE_RANGE2_Y = builder
                .comment("3 分钟档的 Y 半径，默认 1（3 格高）。")
                .comment("Y radius for the 3-minute tier. Default: 1 (3 blocks tall).")
                .defineInRange("range2Y", 1, 0, 16);
        BEE_RANGE3_XZ = builder
                .comment("5 分钟档的 XZ 半径，默认 3（7x7）。")
                .comment("XZ radius for the 5-minute tier. Default: 3 (7x7).")
                .defineInRange("range3XZ", 3, 0, 16);
        BEE_RANGE3_Y = builder
                .comment("5 分钟档的 Y 半径，默认 2（5 格高）。")
                .comment("Y radius for the 5-minute tier. Default: 2 (5 blocks tall).")
                .defineInRange("range3Y", 2, 0, 16);
        BEE_RANGE4_XZ = builder
                .comment("8 分钟及以上档的 XZ 半径，默认 4（9x9）。")
                .comment("XZ radius for the 8-minute-and-above tier. Default: 4 (9x9).")
                .defineInRange("range4XZ", 4, 0, 16);
        BEE_RANGE4_Y = builder
                .comment("8 分钟及以上档的 Y 半径，默认 2（5 格高）。")
                .comment("Y radius for the 8-minute-and-above tier. Default: 2 (5 blocks tall).")
                .defineInRange("range4Y", 2, 0, 16);
        builder.pop();
        builder.pop();

        builder.comment("猫罐设置").push("Cat Jar");
        CAT_ENABLED = builder
                .comment("放置的猫/豹猫罐是否主动驱散附近的苦力怕。")
                .comment("Whether placed cat/ocelot jars actively scare nearby creepers.")
                .define("enabled", true);
        CAT_SCARE_RANGE_XZ = builder
                .comment("驱散范围的水平半宽（格）。")
                .comment("Horizontal half-width of the scare area in blocks.")
                .defineInRange("scareRangeXZ", 4, 1, 32);
        CAT_SCARE_RANGE_Y = builder
                .comment("驱散范围的垂直半高（格）。")
                .comment("Vertical half-height of the scare area in blocks.")
                .defineInRange("scareRangeY", 4, 1, 32);
        builder.pop();

        builder.comment("狼罐设置").push("Wolf Jar");
        WOLF_ENABLED = builder
                .comment("放置的狼罐是否主动驱散附近的骷髅。")
                .comment("Whether placed wolf jars actively scare nearby skeletons.")
                .define("enabled", true);
        WOLF_SCARE_RANGE_XZ = builder
                .comment("驱赶范围的水平半宽（格）。")
                .comment("Horizontal half-width of the scare area in blocks.")
                .defineInRange("scareRangeXZ", 4, 1, 32);
        WOLF_SCARE_RANGE_Y = builder
                .comment("驱赶范围的垂直半高（格）。")
                .comment("Vertical half-height of the scare area in blocks.")
                .defineInRange("scareRangeY", 4, 1, 32);
        builder.pop();

        builder.comment("苦力怕罐").push("Creeper Jar");
        CREEPER_CHARGE_TICKS = builder
                .comment("苦力怕罐完全蓄力所需的时间（tick）。")
                .comment("Ticks required to fully charge a creeper jar.")
                .defineInRange("chargeTicks", 40, 5, 200);
        CREEPER_MAX_DISTANCE = builder
                .comment("苦力怕罐投掷后的最大飞行距离（格）。")
                .comment("Maximum flight distance of a thrown creeper jar in blocks.")
                .defineInRange("maxDistance", 32, 1, 128);
        CREEPER_LOOP_CHARGE = builder
                .comment("蓄满后是否回到零继续蓄力（循环蓄力）。默认 false，蓄满后停在满蓄力状态，松开才投掷。")
                .comment("Whether charging loops back to zero after reaching full charge. Default false: stay at full charge until released.")
                .define("loopCharge", false);
        builder.pop();

        builder.comment("TNT 罐").push("TNT Jar");
        TNT_CHARGE_TICKS = builder
                .comment("TNT 罐完全蓄力所需的时间（tick）。")
                .comment("Ticks required to fully charge a TNT jar.")
                .defineInRange("chargeTicks", 40, 5, 200);
        TNT_MAX_DISTANCE = builder
                .comment("TNT 罐投掷后的最大飞行距离（格）。")
                .comment("Maximum flight distance of a thrown TNT jar in blocks.")
                .defineInRange("maxDistance", 32, 1, 128);
        TNT_LOOP_CHARGE = builder
                .comment("蓄满后是否回到零继续蓄力（循环蓄力）。默认 false，蓄满后停在满蓄力状态，松开才投掷。")
                .comment("Whether charging loops back to zero after reaching full charge. Default false: stay at full charge until released.")
                .define("loopCharge", false);
        TNT_THROW_WITH_JAR = builder
                .comment("投掷 TNT 时是否连同罐子一起扔出，并在落地/命中时瞬间爆炸。默认 true。")
                .comment("Whether a TNT jar is thrown together with the jar and explodes instantly on impact. Default: true.")
                .define("throwWithJar", true);
        TNT_EXPLODE_ON_LANDING_WITHOUT_JAR = builder
                .comment("不连同罐子投掷时，是否让 TNT 在落地/命中时瞬间爆炸。默认 false，使用原版点燃引信。")
                .comment("When thrown without the jar, whether the TNT explodes instantly on impact. Default false: use the vanilla fuse.")
                .define("explodeOnLandingWithoutJar", false);
        builder.pop();

        builder.comment("鸡罐设置").push("Chicken Jar");
        CHICKEN_ENABLED = builder
                .comment("罐内鸡是否可以用空手拿鸡蛋、用刷子拿羽毛，并可喂食 #mob_jar:cdr_chicken 缩短冷却。")
                .comment("Whether a chicken in a jar can give eggs by hand and feathers with a brush, and be fed #mob_jar:cdr_chicken.")
                .define("enabled", true);
        CHICKEN_COOLDOWN_SECONDS = builder
                .comment("鸡产出鸡蛋或羽毛后的冷却时间（秒）。")
                .comment("Cooldown in seconds after a chicken produces an egg or feather.")
                .defineInRange("cooldownSeconds", 600, 1, 86400);
        CHICKEN_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_chicken 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining cooldown removed by feeding an item in #mob_jar:cdr_chicken.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("熊猫罐设置").push("Panda Jar");
        PANDA_ENABLED = builder
                .comment("体弱变种熊猫是否可以用空手拿粘液球，并可喂食 #mob_jar:cdr_panda 缩短冷却。")
                .comment("Whether a weak panda in a jar can give slime balls and be fed #mob_jar:cdr_panda.")
                .define("enabled", true);
        PANDA_COOLDOWN_SECONDS = builder
                .comment("体弱熊猫产出粘液球后的冷却时间（秒）。")
                .comment("Cooldown in seconds after a weak panda produces a slime ball.")
                .defineInRange("cooldownSeconds", 300, 1, 86400);
        PANDA_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_panda 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining cooldown removed by feeding an item in #mob_jar:cdr_panda.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("末影人罐设置").push("Enderman Jar");
        ENDERMAN_ENABLED = builder
                .comment("是否允许手持末影人罐潜行右键空气，传送到玩家上方最高的方块。")
                .comment("Whether a held enderman jar can teleport the player to the highest block above them while sneaking and using it in air.")
                .define("enabled", true);
        ENDERMAN_COOLDOWN_SECONDS = builder
                .comment("末影人传送后的冷却时间（秒）。")
                .comment("Cooldown in seconds after an enderman jar teleport.")
                .defineInRange("cooldownSeconds", 600, 1, 86400);
        ENDERMAN_FEED_REDUCTION = builder
                .comment("喂食 #mob_jar:cdr_enderman 中的物品时，缩短剩余冷却的比例。")
                .comment("Fraction of the remaining cooldown removed by feeding an item in #mob_jar:cdr_enderman.")
                .defineInRange("feedReduction", 0.10D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("狐狸罐设置").push("Fox Jar");
        FOX_ENABLED = builder
                .comment("罐内狐狸是否会把过滤物品收集到相邻容器。")
                .comment("Whether a fox in a jar can collect the filtered item.")
                .define("enabled", true);
        FOX_COLLECT_INTERVAL_TICKS = builder
                .comment("狐狸两次收集尝试之间的 tick 数。")
                .comment("Ticks between fox collection attempts.")
                .defineInRange("collectIntervalTicks", 200, 20, 72000);
        FOX_FOOD_DROP_CHANCE = builder
                .comment("每次收集食物时丢失一个食物的概率。")
                .comment("Chance to lose one collected food item per collection attempt.")
                .defineInRange("foodDropChance", 0.20D, 0.0D, 1.0D);
        FOX_DIRECTION = builder
                .comment("狐狸投放物品的目标容器方向。")
                .comment("Direction of the container the fox deposits into.")
                .defineEnum("direction", Direction.UP);
        builder.pop();

        builder.comment("史莱姆罐设置").push("Slime Jar");
        SLIME_ENABLED = builder
                .comment("罐内史莱姆是否可以在空手右键时给予粘液球。")
                .comment("Whether a slime in a jar gives a slime ball on an empty-hand right-click.")
                .define("enabled", true);
        SLIME_COOLDOWN_SECONDS = builder
                .comment("史莱姆产出粘液球后的冷却时间（秒）。")
                .comment("Cooldown in seconds after a slime gives a slime ball.")
                .defineInRange("cooldownSeconds", 300, 1, 86400);
        builder.pop();

        builder.comment("山羊罐设置").push("Goat Jar");
        GOAT_ENABLED = builder
                .comment("放置的山羊罐是否主动破坏附近方块。")
                .comment("Whether a placed goat jar actively breaks nearby blocks.")
                .define("enabled", true);
        GOAT_BREAK_INTERVAL_TICKS = builder
                .comment("山羊两次破坏尝试之间的 tick 数。")
                .comment("Ticks between goat block-breaking attempts.")
                .defineInRange("breakIntervalTicks", 100, 20, 72000);
        GOAT_HORN_DROP_CHANCE = builder
                .comment("破坏方块时掉落山羊角的概率。")
                .comment("Chance for a broken block to drop a goat horn.")
                .defineInRange("hornDropChance", 0.05D, 0.0D, 1.0D);
        GOAT_BLOCK_WHITELIST = builder
                .comment("山羊可以破坏的方块，支持方块 ID 或 #标签；留空表示所有方块。")
                .comment("Blocks the goat may break. Entries are block IDs or #tags. Empty means all blocks.")
                .defineList("blockWhitelist", List.of(
                        "#minecraft:stones"
                ), o -> o instanceof String);
        GOAT_BLOCK_BLACKLIST = builder
                .comment("山羊不能破坏的方块，支持方块 ID 或 #标签。")
                .comment("Blocks the goat must not break. Entries are block IDs or #tags.")
                .defineList("blockBlacklist", List.of(), o -> o instanceof String);
        builder.pop();

        builder.comment("青蛙罐设置").push("Frog Jar");
        FROG_ENABLED = builder
                .comment("放置的青蛙罐是否捕食小型岩浆怪和小史莱姆。")
                .comment("Whether a placed frog jar eats small magma cubes and slimes.")
                .define("enabled", true);
        FROG_COLLECT_INTERVAL_TICKS = builder
                .comment("青蛙两次捕食尝试之间的 tick 数。")
                .comment("Ticks between frog feeding attempts.")
                .defineInRange("collectIntervalTicks", 100, 20, 72000);
        FROG_DIRECTION = builder
                .comment("青蛙投放物品的目标容器方向。")
                .comment("Direction of the container the frog deposits into.")
                .defineEnum("direction", Direction.UP);
        builder.pop();

        builder.comment("猪灵罐设置").push("Piglin Jar");
        PIGLIN_ENABLED = builder
                .comment("猪灵罐是否可以用金质物品进行以物易物。")
                .comment("Whether a piglin in a jar can barter gold items.")
                .define("enabled", true);
        PIGLIN_DIRECTION = builder
                .comment("猪灵投放交易物品的目标容器方向。")
                .comment("Direction of the container the piglin deposits barter loot into.")
                .defineEnum("direction", Direction.UP);
        builder.pop();

        builder.comment("僵尸村民罐设置").push("Zombie Villager Jar");
        ZOMBIE_VILLAGER_ENABLED = builder
                .comment("僵尸村民罐是否可以用金苹果和虚弱药水开始治愈。")
                .comment("Whether a zombie villager in a jar can be cured with a golden apple and a weakness potion.")
                .define("enabled", true);
        ZOMBIE_VILLAGER_CURE_SECONDS = builder
                .comment("僵尸村民治愈所需时间（秒）。")
                .comment("Seconds required to cure a zombie villager.")
                .defineInRange("cureSeconds", 180, 1, 86400);
        builder.pop();

        builder.comment("烈焰人罐设置").push("Blaze Jar");
        BLAZE_ENABLED = builder
                .comment("放置的烈焰人罐是否加速上方熔炉，并可用可燃物补充加速时间。")
                .comment("Whether a placed blaze jar accelerates the furnace above and can be fed combustibles.")
                .define("enabled", true);
        BLAZE_MAX_SECONDS = builder
                .comment("烈焰人加速时间的上限（秒）。")
                .comment("Maximum stored blaze acceleration time in seconds.")
                .defineInRange("maxSeconds", 600, 1, 86400);
        builder.pop();

        builder.pop();




        builder.comment("生物生长罐").push("Growth Jar");

        builder.comment("通用配置").push("Common Config");
        GROWTH_TIME_SECONDS = builder
                .comment("幼年生物在生长罐里长成成年生物所需的秒数。")
                .comment("Seconds for a baby mob to grow up inside a growth jar.")
                .defineInRange("growthSeconds", 600, 1, 86400);
        GROWTH_ONLY_FRIENDLY = builder
                .comment("是否只允许捕捉友好生物，默认 true。")
                .comment("Whether only friendly mobs can be captured in a growth jar. Default: true.")
                .define("onlyFriendly", true);
        builder.pop();

        builder.pop();

        SPEC = builder.build();
    }
}
