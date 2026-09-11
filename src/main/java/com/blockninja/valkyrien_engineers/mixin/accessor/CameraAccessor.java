package com.blockninja.valkyrien_engineers.mixin.accessor;

import net.minecraft.client.Camera;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {
    @Accessor("xRot")
    void setXRot(float xRot);

    @Accessor("yRot")
    void setYRot(float yRot);

    @Accessor("rotation")
    Quaternionf getRotation();

    @Accessor("forwards")
    Vector3f getForwards();

    @Accessor("up")
    Vector3f getUp();

    @Accessor("left")
    Vector3f getLeft();
}
