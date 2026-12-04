package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public interface MJEntityTags {

    /** 水生实体标签 */
    TagKey<EntityType<?>> AQUATIC_ENTITY = modTag("aquatic_entity");

    private static TagKey<EntityType<?>> modTag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, MobJar.id(name));
    }
}
