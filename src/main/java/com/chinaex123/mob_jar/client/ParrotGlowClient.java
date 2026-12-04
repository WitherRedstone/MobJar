package com.chinaex123.mob_jar.client;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.config.MJServerConfig;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid = MobJar.MODID, value = Dist.CLIENT)
public final class ParrotGlowClient {

    private static final Set<LivingEntity> GLOWING = new HashSet<>();
    private static ClientLevel lastLevel;

    private ParrotGlowClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            clear();
            return;
        }
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }

        if (level.getGameTime() % 5L != 0L) {
            return;
        }

        Set<LivingEntity> next = new HashSet<>();
        int chunkRadius = 4;
        int centerChunkX = minecraft.player.chunkPosition().x;
        int centerChunkZ = minecraft.player.chunkPosition().z;

        for (int chunkX = centerChunkX - chunkRadius; chunkX <= centerChunkX + chunkRadius; chunkX++) {
            for (int chunkZ = centerChunkZ - chunkRadius; chunkZ <= centerChunkZ + chunkRadius; chunkZ++) {
                ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk levelChunk)) {
                    continue;
                }
                for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof MobJarBlockEntity jar)
                            || !MJServerConfig.PARROT_ENABLED.get()
                            || !MobData.isParrot(jar.getStoredMob())) {
                        continue;
                    }
                    AABB area = new AABB(jar.getBlockPos())
                            .inflate(MobData.parrotRangeRadius(jar.getStoredMob()));
                    next.addAll(level.getEntitiesOfClass(LivingEntity.class, area,
                            entity -> isHostile(minecraft, entity)));
                }
            }
        }

        GLOWING.clear();
        GLOWING.addAll(next);
    }

    private static boolean isHostile(Minecraft minecraft, LivingEntity entity) {
        if (entity == minecraft.player || !entity.isAlive() || entity.isSpectator()) {
            return false;
        }
        return entity instanceof Enemy
                || entity.getType().getCategory() == MobCategory.MONSTER;
    }

    public static boolean shouldGlow(Entity entity) {
        return entity instanceof LivingEntity living && GLOWING.contains(living);
    }

    private static void clear() {
        GLOWING.clear();
        lastLevel = null;
    }
}
