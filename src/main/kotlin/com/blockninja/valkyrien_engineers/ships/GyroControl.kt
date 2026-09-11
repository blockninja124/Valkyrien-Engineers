package com.blockninja.valkyrien_engineers.ships

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.ships.ShipPhysicsListener
import org.valkyrienskies.core.api.util.GameTickOnly
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel
import org.valkyrienskies.mod.common.util.toJOML
import org.valkyrienskies.mod.common.util.toJOMLD

@OptIn(VsBeta::class)
class GyroControl: ShipPhysicsListener {
    @Volatile
    var xRot = 0.0
    @Volatile
    var yRot = 0.0

    @Volatile
    var forward_dir: Vector3dc = Vector3d()
    // TODO: available_gyros
    //@Volatile
    //var available_thrusters: MutableMap<Direction, MutableSet<Long>> = mutableMapOf()

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        println(xRot)
        println(yRot)

        // forward_dir is in model space; build the yaw/pitch axes around it so the
        // torque follows whichever way the control block faces.
        val forward = Vector3d(forward_dir)
        if (forward.lengthSquared() < 1e-6) return
        forward.normalize()

        // Yaw spins about model up, pitch about the axis perpendicular to forward and up.
        val up = Vector3d(0.0, 1.0, 0.0)
        val right = forward.cross(up, Vector3d())
        if (right.lengthSquared() < 1e-6) return
        right.normalize()

        // Minecraft's yRot is left-handed (it grows turning right) while torque follows
        // the right-hand rule, so yaw is negated; pitch about the right axis already
        // matches the sign of xRot.

        val strength = physShip.mass
        val torque = Vector3d(up).mul(-yRot * strength)
            .fma(xRot * strength, right)

        physShip.applyModelTorque(torque)
    }


    companion object {
        @OptIn(GameTickOnly::class)
        fun getOrCreate(ship: LoadedServerShip): GyroControl {
            var attach = ship.getAttachment(GyroControl::class.java)
            if (attach == null) {
                attach = GyroControl()
                ship.setAttachment(attach)
            }
            return attach
        }
    }
}