package com.chinaex123.mob_jar.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class MJClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ROTATE_PLACED_MOB;
    public static final ModConfigSpec.IntValue MOB_RENDER_DISTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("生物罐客户端配置").push("display");
        ROTATE_PLACED_MOB = builder
                .comment("罐内生物是否旋转")
                .comment("Whether the mob inside the jar rotates.")
                .translation("config.mob_jar.display.rotate_placed_mob")
                .define("rotatePlacedMob", false);
        MOB_RENDER_DISTANCE = builder
                .comment("罐内生物的最大渲染距离（格），超过后只渲染玻璃罐")
                .comment("Maximum distance in blocks at which the contained mob is rendered.")
                .comment("The glass jar still renders beyond this distance.")
                .translation("config.mob_jar.display.mob_render_distance")
                .defineInRange("mobRenderDistance", 32, 0, 512);
        builder.pop();

        SPEC = builder.build();
    }
}
