package com.chinaex123.mob_jar.client.render;

import com.chinaex123.mob_jar.config.MJClientConfig;
import com.chinaex123.mob_jar.data.mob_data.MobConversionData;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJBlocks;
import com.chinaex123.mob_jar.item.MobConversionJarItem;
import com.chinaex123.mob_jar.item.MobJarItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;

public class MobJarItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static MobJarItemRenderer instance;

    private final Map<StoredMob, Entity> cache = new LinkedHashMap<>(16, 0.75F, true);

    private MobJarItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static MobJarItemRenderer instance() {
        if (instance == null) {
            instance = new MobJarItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack pose,
            MultiBufferSource buffer, int light, int overlay) {
        StoredMob mob = MobJarItem.getStoredMob(stack);
        if (!mob.isEmpty()) {
            Entity entity = getEntity(mob);
            if (entity != null) {
                float angle = MJClientConfig.ROTATE_PLACED_MOB.get()
                        ? (Util.getMillis() % 360000L) / 1000.0F * 60.0F
                        : 0.0F;
                MobJarRenderHelper.renderMob(entity, pose, buffer, light, angle);
            }
        }
        Level level = Minecraft.getInstance().level;
        if (level != null && stack.getItem() instanceof MobConversionJarItem) {
            MobJarRenderHelper.renderOrbitItems(MobConversionData.inputs(mob, level.registryAccess()),
                    pose, buffer, light, overlay, level, Util.getMillis());
        }
        MobJarRenderHelper.renderFluid(MobJarItem.getFluid(stack), pose, buffer, light);
        BlockState shellState = stack.getItem() instanceof BlockItem blockItem
                ? blockItem.getBlock().defaultBlockState()
                : MJBlocks.MOB_JAR.get().defaultBlockState();
        MobJarRenderHelper.renderShell(shellState, pose, buffer, light, overlay);
    }

    private Entity getEntity(StoredMob mob) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }

        Entity existing = this.cache.get(mob);
        if (existing != null && existing.level() == level) {
            return existing;
        }

        Entity created = MobData.createEntity(mob, level);
        if (created == null) {
            return null;
        }
        MobData.prepareDisplayEntity(created);
        if (this.cache.size() >= 32) {
            this.cache.clear();
        }
        this.cache.put(mob, created);
        return created;
    }
}
