package com.chinaex123.mob_jar.client.render;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.init.MJBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Quaternionf;

import java.util.List;

public final class MobJarRenderHelper {

    public static void renderMob(Entity entity, PoseStack pose, MultiBufferSource buffer, int light, float angle) {
        float scale = fitScale(entity);
        pose.pushPose();
        pose.translate(0.5D, 0.08D, 0.5D);
        pose.mulPose(new Quaternionf().rotateY((float) Math.toRadians(-angle)));
        pose.scale(scale, scale, scale);

        entity.setYRot(0.0F);
        entity.yRotO = 0.0F;
        if (entity instanceof LivingEntity living) {
            flattenLivingPose(living);
        }
        entity.tickCount++;
        if (entity instanceof Allay allay) {
            tickAllayHoldAnimation(allay);
        }
        if (entity instanceof LivingEntity living) {
            flattenLivingPose(living);
        }

        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.getRenderer(entity);
        dispatcher.setRenderShadow(false);
        try {
            dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, pose, buffer, light);
        } finally {
            dispatcher.setRenderShadow(true);
        }
        pose.popPose();
    }

    public static void renderOrbitItems(List<ItemStack> items, PoseStack pose, MultiBufferSource buffer,
            int light, int overlay, Level level, long time) {
        if (items.isEmpty()) {
            return;
        }
        float radius = 0.30F;
        float step = (float) (Math.PI * 2.0D / items.size());
        for (int i = 0; i < items.size(); i++) {
            float angle = (float) (time * 0.025D) + step * i;
            double x = 0.5D + Math.cos(angle) * radius;
            double z = 0.5D + Math.sin(angle) * radius;
            double y = 0.28D + Math.sin(time * 0.04D + i * 1.7D) * 0.035D;

            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(new Quaternionf().rotateY((float) -angle));
            pose.scale(0.22F, 0.22F, 0.22F);
            Minecraft.getInstance().getItemRenderer().renderStatic(items.get(i),
                    ItemDisplayContext.GROUND, light, overlay, pose, buffer, level, 0);
            pose.popPose();
        }
    }

    public static void renderWorkstation(ItemStack station, PoseStack pose, MultiBufferSource buffer,
            int light, int overlay, Level level) {
        if (station.isEmpty()) {
            return;
        }

        pose.pushPose();
        pose.translate(0.5D, 0.18D, 0.30D);
        pose.scale(0.24F, 0.24F, 0.24F);
        pose.mulPose(new Quaternionf().rotateY((float) Math.toRadians(45.0D)));
        Minecraft.getInstance().getItemRenderer().renderStatic(station, ItemDisplayContext.FIXED,
                light, overlay, pose, buffer, level, 0);
        pose.popPose();
    }

    public static void renderFluid(FluidStack fluid, PoseStack pose, MultiBufferSource buffer, int light) {
        if (fluid.isEmpty()) {
            return;
        }

        float x1 = 3.25F / 16.0F;
        float x2 = 12.75F / 16.0F;
        float z1 = 3.25F / 16.0F;
        float z2 = 12.75F / 16.0F;
        float yBottom = 1.5F / 16.0F;
        float yTop = 11.7F / 16.0F;
        float innerHeight = yTop - yBottom;

        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(extensions.getStillTexture(fluid));
        int color = extensions.getTintColor(fluid);

        int blockLight = Math.max(LightTexture.block(light), fluid.getFluidType().getLightLevel(fluid));
        int fluidLight = LightTexture.pack(blockLight, LightTexture.sky(light));

        float ratio = (float) fluid.getAmount() / (float) MobJarBlockEntity.FLUID_CAPACITY;
        int steps = Math.clamp((int) Math.ceil(ratio * 16.0F), 1, 16);
        float ySurface = yBottom + innerHeight * steps / 16.0F;

        float u0 = sprite.getU(x1);
        float u1 = sprite.getU(x2);
        float vTop = sprite.getV(1.0F - (ySurface - yBottom));
        float vBottom = sprite.getV(1.0F);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.NORTH, new float[][]{
                {x1, yBottom, z1}, {x1, ySurface, z1}, {x2, ySurface, z1}, {x2, yBottom, z1}});
        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.SOUTH, new float[][]{
                {x1, yBottom, z2}, {x1, ySurface, z2}, {x2, ySurface, z2}, {x2, yBottom, z2}});
        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.WEST, new float[][]{
                {x1, yBottom, z1}, {x1, ySurface, z1}, {x1, ySurface, z2}, {x1, yBottom, z2}});
        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.EAST, new float[][]{
                {x2, yBottom, z1}, {x2, ySurface, z1}, {x2, ySurface, z2}, {x2, yBottom, z2}});
        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.UP, new float[][]{
                {x1, ySurface, z1}, {x1, ySurface, z2}, {x2, ySurface, z2}, {x2, ySurface, z1}});
        quad(consumer, pose, color, fluidLight, u0, u1, vTop, vBottom, Direction.DOWN, new float[][]{
                {x1, yBottom, z1}, {x2, yBottom, z1}, {x2, yBottom, z2}, {x1, yBottom, z2}});
    }

    private static void quad(VertexConsumer consumer, PoseStack pose, int color, int light,
            float u0, float u1, float v0, float v1, Direction face, float[][] positions) {
        for (int i = 0; i < 4; i++) {
            float[] position = positions[i];
            consumer.addVertex(pose.last(), position[0], position[1], position[2])
                    .setColor(color)
                    .setUv(i < 2 ? u0 : u1, (i == 0 || i == 3) ? v1 : v0)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose.last(), face.getStepX(), face.getStepY(), face.getStepZ());
        }
    }

    public static void renderShell(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        renderShell(MJBlocks.MOB_JAR.get().defaultBlockState(), pose, buffer, light, overlay);
    }

    public static void renderShell(BlockState state, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        pose.pushPose();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel model = dispatcher.getBlockModel(state);

        int color = Minecraft.getInstance().getBlockColors().getColor(state, null, null, 0);
        float red = (float) (color >> 16 & 255) / 255.0F;
        float green = (float) (color >> 8 & 255) / 255.0F;
        float blue = (float) (color & 255) / 255.0F;
        RandomSource random = RandomSource.create(42L);

        for (RenderType renderType : model.getRenderTypes(state, random, ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(
                    pose.last(),
                    buffer.getBuffer(RenderTypeHelper.getEntityRenderType(renderType, false)),
                    state,
                    model,
                    red,
                    green,
                    blue,
                    light,
                    overlay,
                    ModelData.EMPTY,
                    renderType);
        }
        pose.popPose();
    }

    private static void flattenLivingPose(LivingEntity living) {
        living.setYHeadRot(0.0F);
        living.yHeadRotO = 0.0F;
        living.setYBodyRot(0.0F);
        living.yBodyRotO = 0.0F;
        living.setXRot(0.0F);
        living.xRotO = 0.0F;
        living.setTicksFrozen(0);
        living.deathTime = 0;
        living.setPose(Pose.STANDING);
        living.walkAnimation.setSpeed(0.0F);
        living.walkAnimation.update(0.0F, 1.0F);
    }

    private static void tickAllayHoldAnimation(Allay allay) {
        if (allay.getMainHandItem().isEmpty()) {
            return;
        }
        for (int i = 0; i < 6 && allay.getHoldingItemAnimationProgress(0.0F) < 1.0F; i++) {
            allay.tick();
            allay.setPos(0.0D, 0.0D, 0.0D);
            allay.setDeltaMovement(Vec3.ZERO);
            allay.setYRot(0.0F);
            allay.yRotO = 0.0F;
            flattenLivingPose(allay);
        }
    }

    private static float fitScale(Entity entity) {
        float width = Math.max(entity.getBbWidth(), 0.05F);
        float height = Math.max(entity.getBbHeight(), 0.05F);
        float scale = Math.min(0.36F / width, 0.60F / height);
        if (entity instanceof LivingEntity living && living.isBaby()) {
            scale *= 0.58F;
        }
        if (entity instanceof Chicken) {
            scale *= 0.65F;
        }
        return Mth.clamp(scale, 0.03F, 1.0F);
    }
}
