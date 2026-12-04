package com.chinaex123.mob_jar.mixin;

import com.chinaex123.mob_jar.client.ParrotGlowClient;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
    private void mobJar$addParrotGlow(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!cir.getReturnValue() && entity.level().isClientSide
                && ParrotGlowClient.shouldGlow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
