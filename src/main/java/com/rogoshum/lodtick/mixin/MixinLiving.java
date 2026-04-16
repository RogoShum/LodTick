package com.rogoshum.lodtick.mixin;

import com.rogoshum.lodtick.ModLoader;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinLiving {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void beginTick(CallbackInfo ci) {
        if (!ModLoader.continueTickLiving((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    public void beginAiStep(CallbackInfo ci) {
        if (!ModLoader.continueTickAI((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }
}