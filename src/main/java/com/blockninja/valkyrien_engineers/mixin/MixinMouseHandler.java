package com.blockninja.valkyrien_engineers.mixin;

import com.blockninja.valkyrien_engineers.client.ModKeyBindings;
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MixinMouseHandler {
    @Shadow @Final private Minecraft minecraft;
    // Mouse move distance (pixels) since last turnPlayer (before smoothing)
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Shadow
    public abstract boolean isMouseGrabbed();

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void valkyrien_engineers$captureRawMouse(CallbackInfo ci) {
        if (!this.isMouseGrabbed() || !this.minecraft.isWindowActive()) return;
        if (this.minecraft.player == null) return;
        if (!(this.minecraft.player.getVehicle() instanceof ControlSeatEntity seat)) return;
        if (ModKeyBindings.INSTANCE.getFreecam().isDown()) return;

        int invert = this.minecraft.options.invertYMouse().get() ? -1 : 1;
        seat.accumulateMouse(this.accumulatedDX, this.accumulatedDY * invert);
    }
}
