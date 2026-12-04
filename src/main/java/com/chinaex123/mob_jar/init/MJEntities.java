package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.common.entity.ThrownCreeperJar;
import com.chinaex123.mob_jar.common.entity.ThrownTnt;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJEntities {
    DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MobJar.MODID);

    /** 苦力怕罐投掷物实体 */
    DeferredHolder<EntityType<?>, EntityType<ThrownCreeperJar>> THROWN_CREEPER_JAR =
            ENTITIES.register("thrown_creeper_jar", () -> EntityType.Builder
                    .<ThrownCreeperJar>of(ThrownCreeperJar::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("thrown_creeper_jar"));

    /** TNT投掷物实体 */
    DeferredHolder<EntityType<?>, EntityType<ThrownTnt>> THROWN_TNT =
            ENTITIES.register("thrown_tnt", () -> EntityType.Builder
                    .<ThrownTnt>of(ThrownTnt::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("thrown_tnt"));

    static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
