package com.chinaex123.mob_jar.compat.jade;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.block.MobJarBlock;
import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin(MobJar.MODID)
public class MobJarJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MobJarJadeProvider.INSTANCE, MobJarBlock.class);
    }

    public enum MobJarJadeProvider implements IBlockComponentProvider {
        INSTANCE;

        private static final ResourceLocation UID =
                ResourceLocation.fromNamespaceAndPath(MobJar.MODID, "mob_jar");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof MobJarBlockEntity jar)) {
                return;
            }
            StoredMob mob = jar.getStoredMob();
            if (mob.isEmpty()) {
                return;
            }

            Component customName = MobData.customName(mob);
            tooltip.add(Component.translatable("tooltip.mob_jar.jade.mob",
                    customName != null ? customName : MobData.speciesName(mob)));
            Component variant = MobData.variantName(mob);
            if (variant != null) {
                tooltip.add(Component.translatable("tooltip.mob_jar.jade.variant", variant));
            }
            if (mob.baby()) {
                tooltip.add(Component.translatable("tooltip.mob_jar.jade.baby"));
                long remaining = MobData.remainingGrowthTicks(mob);
                if (remaining > 0L) {
                    tooltip.add(Component.translatable("tooltip.mob_jar.jade.growth",
                            MobData.formatTicks(remaining)));
                }
            }

            for (Component line : jar.getBehaviorJadeLines()) {
                tooltip.add(line);
            }
        }
    }
}
