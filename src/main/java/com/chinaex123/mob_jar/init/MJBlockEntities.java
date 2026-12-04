package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJBlockEntities {
    DeferredRegister<BlockEntityType<?>> BLOCKS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MobJar.MODID);

    /*9* 生物罐实体 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<MobJarBlockEntity>> MOB_JAR = BLOCKS.register("mob_jar",
            () -> BlockEntityType.Builder.of(MobJarBlockEntity::new, MJBlocks.MOB_JAR.get(),
                    MJBlocks.MOB_GROWTH_JAR.get(), MJBlocks.MOB_CONVERSION_JAR.get()).build(null));

    static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
