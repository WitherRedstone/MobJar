package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.block.MobJarBlock;
import com.chinaex123.mob_jar.init.MJBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStatesProvider extends BlockStateProvider {
    public ModBlockStatesProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MobJar.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        waterloggedJar(MJBlocks.MOB_JAR.get(), new ModelFile.UncheckedModelFile(modLoc("block/mob_jar")));
        waterloggedJar(MJBlocks.MOB_GROWTH_JAR.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/mob_growth_jar")));
        waterloggedJar(MJBlocks.MOB_CONVERSION_JAR.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/mob_conversion_jar")));
    }

    private void waterloggedJar(Block block, ModelFile model) {
        getVariantBuilder(block)
                .partialState().with(MobJarBlock.WATERLOGGED, false)
                .modelForState().modelFile(model).addModel()
                .partialState().with(MobJarBlock.WATERLOGGED, true)
                .modelForState().modelFile(model).addModel();
    }
}
