package com.chinaex123.mob_jar.client.render;

import com.chinaex123.mob_jar.block.MobJarBlock;
import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.config.MJClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class MobJarRenderer implements BlockEntityRenderer<MobJarBlockEntity> {

    public MobJarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MobJarBlockEntity jar, float partialTick, PoseStack pose, MultiBufferSource buffer,
            int light, int overlay) {
        MobJarRenderHelper.renderWorkstation(jar.getDisplayItem(), pose, buffer, light, overlay, jar.getLevel());

        Entity entity = jar.getClientEntity();
        if (entity != null && shouldRenderMob(jar)) {
            long time = jar.getLevel() == null ? 0L : jar.getLevel().getGameTime();
            float angle = MJClientConfig.ROTATE_PLACED_MOB.get()
                    ? (time + partialTick) * 1.4F
                    : MobJarBlockEntity.snapDisplayYaw(jar.getDisplayYaw());
            MobJarRenderHelper.renderMob(entity, pose, buffer, light, angle);
        }
        List<ItemStack> orbitItems = jar.getOrbitItems();
        if (!orbitItems.isEmpty()) {
            long time = jar.getLevel() == null ? 0L : jar.getLevel().getGameTime();
            MobJarRenderHelper.renderOrbitItems(orbitItems, pose, buffer, light, overlay, jar.getLevel(), time);
        }
        FluidStack fluid = jar.getFluid();
        if (fluid.isEmpty() && jar.getBlockState().getValue(MobJarBlock.WATERLOGGED)) {
            fluid = new FluidStack(Fluids.WATER, MobJarBlockEntity.FLUID_CAPACITY);
        }
        MobJarRenderHelper.renderFluid(fluid, pose, buffer, light);
        MobJarRenderHelper.renderShell(jar.getBlockState(), pose, buffer, light, overlay);
    }

    private static boolean shouldRenderMob(MobJarBlockEntity jar) {
        int limit = MJClientConfig.MOB_RENDER_DISTANCE.get();
        if (limit <= 0) {
            return false;
        }

        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = jar.getBlockPos().getX() + 0.5D - camera.x;
        double dy = jar.getBlockPos().getY() + 0.5D - camera.y;
        double dz = jar.getBlockPos().getZ() + 0.5D - camera.z;
        return dx * dx + dy * dy + dz * dz <= (double) limit * limit;
    }
}
