package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.init.MJBlockTags;
import com.chinaex123.mob_jar.init.MJBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MobJar.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(MJBlocks.MOB_JAR.get())
                .add(MJBlocks.MOB_GROWTH_JAR.get())
                .add(MJBlocks.MOB_CONVERSION_JAR.get());
        tag(Tags.Blocks.NEEDS_WOOD_TOOL)
                .add(MJBlocks.MOB_JAR.get())
                .add(MJBlocks.MOB_GROWTH_JAR.get())
                .add(MJBlocks.MOB_CONVERSION_JAR.get());

        tag(MJBlockTags.SNOW_GOLEM_ATTACK_TARGET)
                .addTag(BlockTags.ICE)
                .add(Blocks.SNOW_BLOCK);
    }
}
