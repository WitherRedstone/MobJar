package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJDataComponents {
    DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MobJar.MODID);

    /** 存储生物组件 */
    DeferredHolder<DataComponentType<?>, DataComponentType<StoredMob>> STORED_MOB =
            DATA_COMPONENTS.registerComponentType("stored_mob", builder -> builder
                    .persistent(StoredMob.CODEC)
                    .networkSynchronized(StoredMob.STREAM_CODEC));

    /** 流体内容组件 */
    DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID =
            DATA_COMPONENTS.registerComponentType("fluid", builder -> builder
                    .persistent(SimpleFluidContent.CODEC)
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    static void register(IEventBus eventBus){
        DATA_COMPONENTS.register(eventBus);
    }
}
