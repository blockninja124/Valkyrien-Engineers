package com.blockninja.valkyrien_engineers.mixin;

import com.blockninja.valkyrien_engineers.client.ModKeyBindings;
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity {
    @Shadow
    public abstract Entity getVehicle();

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void mymod$handlePassengerTurn(double yRot, double xRot, CallbackInfo ci) {
        if (this.getVehicle() instanceof ControlSeatEntity) {
            if (ModKeyBindings.INSTANCE.getFreecam().isDown()) return;
            // Mouse input is handled in MixinMouseHandler this mixin just stops the player head/camera from moving
            ci.cancel();
        }
    }
}
