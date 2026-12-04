package com.chinaex123.mob_jar.common.behavior;

import com.chinaex123.mob_jar.blockentity.MobJarBlockEntity;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public record MobJarContext(Level level, BlockPos pos, MobJarBlockEntity jar, StoredMob mob) {

    public boolean isClientSide() {
        return this.level.isClientSide();
    }

    public boolean isServerSide() {
        return !this.level.isClientSide();
    }

    public ServerLevel serverLevel() {
        return (ServerLevel) this.level;
    }
}
