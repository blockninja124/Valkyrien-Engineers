package com.blockninja.valkyrien_engineers.mixin;

import com.blockninja.valkyrien_engineers.client.ZoomStorage;
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.world.RaycastUtilsKt;

@Mixin(value = Camera.class, priority = 1001)
public abstract class MixinCamera {

    @Shadow
    private Vec3 position;

    @Shadow
    @Final
    private Vector3f forwards;

    @Shadow
    private Entity entity;

    /**
     * This is a REALLY ugly mixin.
     * <br>
     * Hopefully I can add an API to VS to do this cleaner
     */
    @WrapOperation(
        method = "setupWithShipMounted",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;move(DDD)V"
        )
    )
    private void ve$zoom(
            Camera camera,
            double distanceOffset,
            double verticalOffset,
            double horizontalOffset,
            Operation<Void> original
    ) {
        if (
                Minecraft.getInstance().player != null
                && Minecraft.getInstance().player.getVehicle() instanceof ControlSeatEntity vehicle
                && this.entity != null
        ) {
            Level level = this.entity.level();
            Ship ship = VSGameUtilsKt.getShipManagingPos(level, vehicle.position());

            if (ship != null) {
                double distance = ZoomStorage.INSTANCE.getDistance();

                distanceOffset = -maxZoomIgnoring(
                        level,
                        distance,
                        ship.getId()
                );
            }
        }
        original.call(camera, distanceOffset, verticalOffset, horizontalOffset);
    }

    /**
     * Does the same as VS getMaxZoomIgnoringMountedShip
     */
    @Unique
    private double maxZoomIgnoring(final Level level, double maxZoom, final Long toIgnore) {
        for (int i = 0; i < 8; ++i) {
            float f = (float) ((i & 1) * 2 - 1) * 0.1F;
            float g = (float) ((i >> 1 & 1) * 2 - 1) * 0.1F;
            float h = (float) ((i >> 2 & 1) * 2 - 1) * 0.1F;

            Vec3 from = this.position.add(f, g, h);
            Vec3 to = new Vec3(
                this.position.x - (double) this.forwards.x() * maxZoom + f,
                this.position.y - (double) this.forwards.y() * maxZoom + g,
                this.position.z - (double) this.forwards.z() * maxZoom + h);

            HitResult hit = RaycastUtilsKt.clipIncludeShips(level,
                new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity),
                true, toIgnore);

            if (hit.getType() != HitResult.Type.MISS) {
                double d = hit.getLocation().distanceTo(this.position);
                if (d < maxZoom) {
                    maxZoom = d;
                }
            }
        }
        return maxZoom;
    }
}
