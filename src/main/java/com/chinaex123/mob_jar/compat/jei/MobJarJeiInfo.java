package com.chinaex123.mob_jar.compat.jei;

import com.chinaex123.mob_jar.init.MJEntityTags;
import com.google.common.collect.ImmutableMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.Map;

final class MobJarJeiInfo {

    private static final Map<String, String> ABILITY_KEYS = ImmutableMap.<String, String>builder()
            .put("minecraft:allay", "jei.mob_jar.info.allay")
            .put("minecraft:armadillo", "jei.mob_jar.info.armadillo")
            .put("minecraft:axolotl", "jei.mob_jar.info.axolotl")
            .put("minecraft:bat", "jei.mob_jar.info.bat")
            .put("minecraft:bee", "jei.mob_jar.info.bee")
            .put("minecraft:cat", "jei.mob_jar.info.cat")
            .put("minecraft:chicken", "jei.mob_jar.info.chicken")
            .put("minecraft:cow", "jei.mob_jar.info.cow")
            .put("minecraft:creeper", "jei.mob_jar.info.creeper")
            .put("minecraft:dolphin", "jei.mob_jar.info.dolphin")
            .put("minecraft:enderman", "jei.mob_jar.info.enderman")
            .put("minecraft:fox", "jei.mob_jar.info.fox")
            .put("minecraft:glow_squid", "jei.mob_jar.info.glow_squid")
            .put("minecraft:goat", "jei.mob_jar.info.goat")
            .put("minecraft:frog", "jei.mob_jar.info.frog")
            .put("minecraft:slime", "jei.mob_jar.info.slime")
            .put("minecraft:mooshroom", "jei.mob_jar.info.mooshroom")
            .put("minecraft:ocelot", "jei.mob_jar.info.ocelot")
            .put("minecraft:panda", "jei.mob_jar.info.panda")
            .put("minecraft:parrot", "jei.mob_jar.info.parrot")
            .put("minecraft:pufferfish", "jei.mob_jar.info.pufferfish")
            .put("minecraft:rabbit", "jei.mob_jar.info.rabbit")
            .put("minecraft:sheep", "jei.mob_jar.info.sheep")
            .put("minecraft:sniffer", "jei.mob_jar.info.sniffer")
            .put("minecraft:snow_golem", "jei.mob_jar.info.snow_golem")
            .put("minecraft:squid", "jei.mob_jar.info.squid")
            .put("minecraft:tnt", "jei.mob_jar.info.tnt")
            .put("minecraft:turtle", "jei.mob_jar.info.turtle")
            .put("minecraft:villager", "jei.mob_jar.info.villager")
            .put("minecraft:wandering_trader", "jei.mob_jar.info.wandering_trader")
            .put("minecraft:wolf", "jei.mob_jar.info.wolf")
            .put("minecraft:piglin", "jei.mob_jar.info.piglin")
            .put("minecraft:zombie_villager", "jei.mob_jar.info.zombie_villager")
            .put("minecraft:blaze", "jei.mob_jar.info.blaze")
            .build();

    static List<Component> lines(EntityType<?> type, ResourceLocation id, boolean growthJar) {
        var lines = new java.util.ArrayList<Component>(5);
        lines.add(Component.translatable(
                growthJar ? "jei.mob_jar.info.growth_header" : "jei.mob_jar.info.header",
                type.getDescription()));

        if (type.is(MJEntityTags.AQUATIC_ENTITY)) {
            lines.add(Component.translatable("jei.mob_jar.info.aquatic"));
        }

        String abilityKey = ABILITY_KEYS.get(id.toString());
        lines.add(abilityKey == null
                ? Component.translatable("jei.mob_jar.info.no_ability")
                : Component.translatable(abilityKey));

        if (growthJar) {
            lines.add(Component.translatable("jei.mob_jar.info.growth_note"));
        }
        return lines;
    }
}
