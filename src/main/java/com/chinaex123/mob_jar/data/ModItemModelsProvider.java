package com.chinaex123.mob_jar.data;

import com.chinaex123.mob_jar.MobJar;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelsProvider extends ItemModelProvider {
    public ModItemModelsProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MobJar.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
    }
}
