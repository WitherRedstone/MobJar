package com.chinaex123.mob_jar.common.entity;

import com.chinaex123.mob_jar.init.MJEntities;
import com.chinaex123.mob_jar.init.MJItems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownCreeperJar extends ThrowableItemProjectile {

    private static final EntityDataAccessor<Boolean> DATA_CHARGED = SynchedEntityData.defineId(
            ThrownCreeperJar.class, EntityDataSerializers.BOOLEAN);

    private float maxDistance = 32.0F;
    private float explosionPower = -1.0F;
    private Vec3 startPos = Vec3.ZERO;
    private boolean exploded;

    public ThrownCreeperJar(EntityType<? extends ThrownCreeperJar> entityType, Level level) {
        super(entityType, level);
        this.startPos = this.position();
    }

    public ThrownCreeperJar(Level level, LivingEntity shooter, ItemStack stack, boolean charged, float maxDistance) {
        this(level, shooter, stack, charged, maxDistance, -1.0F);
    }

    public ThrownCreeperJar(Level level, LivingEntity shooter, ItemStack stack, boolean charged,
                            float maxDistance, float explosionPower) {
        super(MJEntities.THROWN_CREEPER_JAR.get(), shooter, level);
        this.setItem(stack);
        this.setCharged(charged);
        this.maxDistance = Math.max(1.0F, maxDistance);
        this.explosionPower = explosionPower;
        this.startPos = this.position();
    }

    @Override
    protected Item getDefaultItem() {
        return MJItems.MOB_JAR.get();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGED, false);
    }

    public boolean isCharged() {
        return this.entityData.get(DATA_CHARGED);
    }

    public void setCharged(boolean charged) {
        this.entityData.set(DATA_CHARGED, charged);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Charged", this.isCharged());
        compound.putFloat("MaxDistance", this.maxDistance);
        compound.putFloat("ExplosionPower", this.explosionPower);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setCharged(compound.getBoolean("Charged"));
        this.maxDistance = Math.max(1.0F, compound.getFloat("MaxDistance"));
        this.explosionPower = compound.contains("ExplosionPower") ? compound.getFloat("ExplosionPower") : -1.0F;
        this.startPos = this.position();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !this.exploded
                && this.position().distanceToSqr(this.startPos) >= this.maxDistance * this.maxDistance) {
            this.explode();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        this.explode();
    }

    private void explode() {
        if (this.exploded || this.level().isClientSide) {
            return;
        }
        this.exploded = true;
        float power = this.explosionPower > 0.0F
                ? this.explosionPower
                : (this.isCharged() ? 6.0F : 3.0F);
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), power,
                Level.ExplosionInteraction.MOB);
        this.discard();
    }
}
