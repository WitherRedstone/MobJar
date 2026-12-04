package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.item.MobConversionJarItem;
import com.chinaex123.mob_jar.item.MobGrowthJarItem;
import com.chinaex123.mob_jar.item.MobJarItem;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJItems {
    DeferredRegister.Items ITEMS = DeferredRegister.createItems(MobJar.MODID);

    /** 生物瓶 */
    DeferredItem<MobJarItem> MOB_JAR = ITEMS.registerItem("mob_jar",
            properties -> new MobJarItem(MJBlocks.MOB_JAR.get(), properties), new Item.Properties().stacksTo(1));
    /** 生物生长瓶 */
    DeferredItem<MobJarItem> MOB_GROWTH_JAR = ITEMS.registerItem("mob_growth_jar",
            properties -> new MobGrowthJarItem(MJBlocks.MOB_GROWTH_JAR.get(), properties), new Item.Properties().stacksTo(1));
    /** 生物转换罐 */
    DeferredItem<MobJarItem> MOB_CONVERSION_JAR = ITEMS.registerItem("mob_conversion_jar",
            properties -> new MobConversionJarItem(MJBlocks.MOB_CONVERSION_JAR.get(), properties), new Item.Properties().stacksTo(1));

    static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}
