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
import org.valkyrienskies.core.impl.shadow.yR
import org.valkyrienskies.mod.common.command.toNiceString
import org.valkyrienskies.mod.common.util.toJOML
import org.valkyrienskies.mod.common.util.toJOMLD

@OptIn(VsBeta::class)
class GyroControl: ShipPhysicsListener {
    @Volatile
    var xRot = 0.0
    @Volatile
    var yRot = 0.0

    /** Roll command from Q/E. -1 = roll left, 1 = roll right, 0 = hold level. */
    @Volatile
    var roll = 0.0

    /**
     * The "forward direction" of the ship in model space.
     * E.g. what the xRot (pitch) and yRot (yaw) should be based around
     */
    @Volatile
    var forward_dir: Vector3dc = Vector3d()

    // TODO: available_gyros
    //@Volatile
    //var available_thrusters: MutableMap<Direction, MutableSet<Long>> = mutableMapOf()

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        // angularVelocity is in worldspace, and is radians
        println(physShip.angularVelocity.toNiceString())

        val forward = Vector3d(forward_dir)
        if (forward.lengthSquared() < 1e-6) return
        forward.normalize()

        // Yaw spins about model up, pitch about the axis perpendicular to forward and up.
        val up = Vector3d(0.0, 1.0, 0.0)
        val right = forward.cross(up, Vector3d())
        if (right.lengthSquared() < 1e-6) return
        right.normalize()

        // The velocity of the ship in Model space axis
        val omega = physShip.worldToShip.transformDirection(Vector3d(physShip.angularVelocity))
        val pitchRate =  omega.dot(right)
        val yawRate   = -omega.dot(forward.cross(right, Vector3d()))
        val rollRate  =  omega.dot(forward)
        println("pyr:")
        println(pitchRate)
        println(yawRate)
        println(rollRate)
        println("---")
        
        // Should change this later
        val strength = physShip.mass * 10

        val torque = Vector3d(up).mul(-yRot * strength)
            .fma(xRot * strength, right)
            .fma(-roll * strength * 0.8, forward)

        val yawAxis = forward.cross(right, Vector3d())
        // Damp any rotation the player isn't actively commanding on that axis.
        if (xRot == 0.0) torque.fma(-pitchRate * strength * 0.8, right)
        if (yRot == 0.0) torque.fma(yawRate * strength * 0.8, yawAxis)
        if (roll == 0.0) torque.fma(-rollRate * strength * 0.8, forward)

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