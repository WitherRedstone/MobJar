package com.chinaex123.mob_jar.block;

import com.chinaex123.mob_jar.init.MJItems;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BaseEntityBlock;

public class MobGrowthJarBlock extends MobJarBlock {

    public static final MapCodec<MobGrowthJarBlock> CODEC = simpleCodec(MobGrowthJarBlock::new);

    public MobGrowthJarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected Item getJarItem() {
        return MJItems.MOB_GROWTH_JAR.get();
    }
}
