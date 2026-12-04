package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.block.MobConversionJarBlock;
import com.chinaex123.mob_jar.block.MobGrowthJarBlock;
import com.chinaex123.mob_jar.block.MobJarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface MJBlocks {
    DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MobJar.MODID);

    /* 生物罐 */
    DeferredBlock<MobJarBlock> MOB_JAR = BLOCKS.registerBlock("mob_jar", MobJarBlock::new, BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE)
            .strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion()
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)
            .instabreak());

    /* 生物生长罐 */
    DeferredBlock<MobGrowthJarBlock> MOB_GROWTH_JAR = BLOCKS.registerBlock("mob_growth_jar", MobGrowthJarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .instabreak());

    /* 生物转换罐 */
    DeferredBlock<MobConversionJarBlock> MOB_CONVERSION_JAR = BLOCKS.registerBlock("mob_conversion_jar",
            MobConversionJarBlock::new, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .instabreak());

    static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }
}
