package com.chinaex123.mob_jar.mixin;

import com.chinaex123.mob_jar.common.behavior.AvoidCatJarGoal;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class CreeperMixin {

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void mobjar$addAvoidCatJarGoal(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        creeper.goalSelector.addGoal(3, new AvoidCatJarGoal(creeper));
    }
}
