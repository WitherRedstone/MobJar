package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.init.MJItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, MobJar.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        tag(MJItemTags.CDR_ARMADILLO)
                .add(Items.SPIDER_EYE);
        tag(MJItemTags.CDR_CHICKEN)
                .addTag(Tags.Items.SEEDS);
        tag(MJItemTags.CDR_SQUID)
                .addTag(Tags.Items.FOODS_RAW_FISH);
        tag(MJItemTags.CDR_PARROT)
                .addTag(Tags.Items.SEEDS);
        tag(MJItemTags.CDR_RABBIT)
                .addTag(Tags.Items.CROPS_CARROT);
        tag(MJItemTags.CDR_SHEEP)
                .addTag(Tags.Items.CROPS_WHEAT);
        tag(MJItemTags.CDR_SNIFFER)
                .add(Items.TORCHFLOWER_SEEDS);
        tag(MJItemTags.CDR_TURTLE)
                .add(Items.SEAGRASS);
        tag(MJItemTags.CDR_AXOLOTL)
                .add(Items.TROPICAL_FISH);
        tag(MJItemTags.CDR_PANDA)
                .add(Items.BAMBOO);
        tag(MJItemTags.CDR_BEE)
                .addTag(ItemTags.FLOWERS);
        tag(MJItemTags.CDR_SNOW_GOLEM);
        tag(MJItemTags.CDR_ENDERMAN)
                .add(Items.CHORUS_FRUIT);
        tag(MJItemTags.CDR_FOX)
                .add(Items.SWEET_BERRIES);
        tag(MJItemTags.CDR_GOAT)
                .addTag(Tags.Items.CROPS_WHEAT);
        tag(MJItemTags.CDR_FROG)
                .addTag(Tags.Items.SLIME_BALLS);

        tag(MJItemTags.FUNCTION_BEE_60S)
                .add(Items.HONEY_BOTTLE);
        tag(MJItemTags.FUNCTION_BEE_30S)
                .add(Items.HONEYCOMB);

    }
}
