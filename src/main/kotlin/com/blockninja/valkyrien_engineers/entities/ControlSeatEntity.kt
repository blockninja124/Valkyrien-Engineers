package com.blockninja.valkyrien_engineers.entities

import com.blockninja.valkyrien_engineers.client.ModKeyBindings
import com.blockninja.valkyrien_engineers.client.ZoomStorage
import com.blockninja.valkyrien_engineers.packets.controls.ControlSeatInputPacket
import com.blockninja.valkyrien_engineers.packets.controls.ControlSeatMousePacket
import com.blockninja.valkyrien_engineers.packets.controls.ToggleDampenersPacket
import com.blockninja.valkyrien_engineers.packets.screens.c2s.RequestTriScreenPacket
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import org.joml.Vector3f
import org.valkyrienskies.mod.common.config.VSKeyBindings
import org.valkyrienskies.mod.common.getShipManagingPos
import org.valkyrienskies.mod.common.vsCore

class ControlSeatEntity(entityType: EntityType<*>, level: Level) : Entity(entityType, level) {
    init {
        // Don't prevent blocks colliding with this entity from being placed
        blocksBuilding = false
        // Don't collide with terrain
        noPhysics = true
    }

    override fun shouldRender(x: Double, y: Double, z: Double): Boolean {
        return false
    }
    override fun tick() {
        super.tick()
        if (!level().isClientSide && passengers.isEmpty()) {
            // Kill this entity if nothing is riding it
            kill()
            return
        }

        if (level().isClientSide) {
            sendDrivingPacket()
            sendMousePacket()
        }
    }

    override fun kill() {
        // This doesn't work every single time, not sure why
        with (vsCore.simplePacketNetworking) {
            ControlSeatMousePacket(0.0, 0.0).sendToServer()
            ControlSeatInputPacket(Vector3f(), 0.0f, false).sendToServer()
        }
        super.kill()
    }

    private fun sendDrivingPacket() {
        // todo: custom keybinds for going up down and all around but for now lets just use the mc defaults
        val opts = Minecraft.getInstance().options
        val forward = opts.keyUp.isDown
        val backward = opts.keyDown.isDown
        val left = opts.keyLeft.isDown
        val right = opts.keyRight.isDown
        val up = opts.keyJump.isDown
        val sprint = this.controllingPassenger?.isSprinting == true
        val down = VSKeyBindings.shipDown.get().isDown

        val rollLeft = ModKeyBindings.rollLeft.isDown
        val rollRight = ModKeyBindings.rollRight.isDown

        if (ModKeyBindings.backcam.consumeClick()) {
            if (opts.cameraType == CameraType.FIRST_PERSON) {
                opts.cameraType = CameraType.THIRD_PERSON_BACK
            } else {
                opts.cameraType = CameraType.FIRST_PERSON
            }
        }

        if (ModKeyBindings.dampeners.consumeClick()) {
            with(vsCore.simplePacketNetworking) {
                ToggleDampenersPacket().sendToServer()
            }
        }

        if (ModKeyBindings.controlPanel.consumeClick()) {
            with(vsCore.simplePacketNetworking) {
                RequestTriScreenPacket(RequestTriScreenPacket.TriScreenType.CONTROL, level().getShipManagingPos(blockPosition())?.id ?: -1).sendToServer()
            }
        }

        val impulse = Vector3f()
        impulse.z = if (forward == backward) 0.0f else if (forward) 1.0f else -1.0f
        impulse.x = if (left == right) 0.0f else if (left) 1.0f else -1.0f
        impulse.y = if (up == down) 0.0f else if (up) 1.0f else -1.0f

        val roll = if (rollLeft == rollRight) 0.0f else if (rollLeft) -1.0f else 1.0f

        with(vsCore.simplePacketNetworking) {
            ControlSeatInputPacket(impulse, roll, sprint).sendToServer()
        }
    }

    override fun ejectPassengers() {
        super.ejectPassengers()
        with(vsCore.simplePacketNetworking) {
            ControlSeatInputPacket(Vector3f(), 0.0f, false).sendToServer()
        }

        ZoomStorage.distance = 4.0
    }

    override fun defineSynchedData() {}

    override fun readAdditionalSaveData(p0: CompoundTag) {}

    override fun addAdditionalSaveData(p0: CompoundTag) {}

    // Only updated/stored in client
    private var mouseDX = 0.0
    private var mouseDY = 0.0
    private var xRotOld = 0.0
    private var yRotOld = 0.0

    // Called from client side every frame with the raw mouse movement (pixels)
    fun accumulateMouse(dx: Double, dy: Double) {
        mouseDX += dx
        mouseDY += dy
    }

    // Sends the total mouse movement from the whole tick, so it doesn't depend on fps
    private fun sendMousePacket() {
        var xRot = mouseDY
        var yRot = mouseDX
        mouseDX = 0.0
        mouseDY = 0.0

        val pitchUp = ModKeyBindings.pitchUp.isDown
        val pitchDown = ModKeyBindings.pitchDown.isDown
        if (pitchUp || pitchDown) {
            xRot = if (pitchUp == pitchDown) 0.0 else if (pitchUp) -ARROW_PIXELS else ARROW_PIXELS
        }

        val yawLeft = ModKeyBindings.yawLeft.isDown
        val yawRight = ModKeyBindings.yawRight.isDown
        if (yawLeft || yawRight) {
            yRot = if (yawLeft == yawRight) 0.0 else if (yawLeft) -ARROW_PIXELS else ARROW_PIXELS
        }

        // Save on packet spam
        if (xRot != xRotOld || yRot != yRotOld) {
            with(vsCore.simplePacketNetworking) {
                ControlSeatMousePacket(xRot, yRot).sendToServer()
            }
            xRotOld = xRot
            yRotOld = yRot
        }
    }

    companion object {
        // Fake mouse movement (pixel/tick) for each arrow key
        private const val ARROW_PIXELS = 20.0
    }
}
