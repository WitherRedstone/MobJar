package com.chinaex123.mob_jar.common.entity;

import com.chinaex123.mob_jar.init.MJEntities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownTnt extends ThrowableItemProjectile {

    private float maxDistance = 32.0F;
    private Vec3 startPos = Vec3.ZERO;
    private boolean exploded;

    public ThrownTnt(EntityType<? extends ThrownTnt> entityType, Level level) {
        super(entityType, level);
        this.startPos = this.position();
    }

    public ThrownTnt(Level level, LivingEntity shooter, float maxDistance) {
        super(MJEntities.THROWN_TNT.get(), shooter, level);
        this.setItem(new ItemStack(Items.TNT));
        this.maxDistance = Math.max(1.0F, maxDistance);
        this.startPos = this.position();
    }

    @Override
    protected Item getDefaultItem() {
        return Items.TNT;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("MaxDistance", this.maxDistance);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.maxDistance = Math.max(1.0F, compound.getFloat("MaxDistance"));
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
        this.level().explode(this, this.getX(), this.getY(), this.getZ(), 4.0F,
                Level.ExplosionInteraction.TNT);
        this.discard();
    }
}
