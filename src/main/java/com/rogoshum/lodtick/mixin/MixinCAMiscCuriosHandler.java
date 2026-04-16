package com.rogoshum.lodtick.mixin;

import com.xiaoyue.celestial_artifacts.events.CAMiscCuriosHandler;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.EnderManAngerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CAMiscCuriosHandler.class)
public class MixinCAMiscCuriosHandler {

    @Inject(method = "onEnderManAnger", at = @At("HEAD"), cancellable = true, remap = false)
    private static void atEnderManAnger(EnderManAngerEvent event, CallbackInfo ci) {
        Player player = event.getPlayer();
        EnderMan enderMan = event.getEntity();

        Vec3 playerViewDirection = player.getViewVector(1.0F).normalize();
        Vec3 endermanToPlayer = new Vec3(
                enderMan.getX() - player.getX(),
                enderMan.getEyeY() - player.getEyeY(),
                enderMan.getZ() - player.getZ()
        );
        double distance = endermanToPlayer.length();
        endermanToPlayer = endermanToPlayer.normalize();
        double viewDotProduct = playerViewDirection.dot(endermanToPlayer);

        if (viewDotProduct <= 1.0D - 0.025D / distance) {
            ci.cancel();
        }
    }
}