package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.Direction
import org.joml.Vector3d
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel
import kotlin.math.pow

@OptIn(VsBeta::class)
class GyroModule() : Module<GyroModule.GyroData>() {

    class GyroData(name: String, @VisibleInControlPanel(min = 0.0, max = 100.0) var strength: Int): BaseData("valkyrien_engineers:gyroscope", name)

    @Volatile
    var xRot = 0.0
    @Volatile
    var yRot = 0.0

    @Volatile
    var roll = 0.0

    @OptIn(PhysTickOnly::class)
    override fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel) {
        // angularVelocity is in worldspace, and is radians
        //println(physShip.angularVelocity.toNiceString())

        val forward = Vector3d(master.forward_dir)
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
        //println("pyr:")
        //println(pitchRate)
        //println(yawRate)
        //println(rollRate)
        //println("---")

        val strength = blocks.values.sumOf { data -> (data.strength * 1000) }

        val torque = Vector3d(up).mul(-yRot * strength)
            .fma(xRot * strength, right)
            .fma(-roll * strength * 0.8, forward)

        val yawAxis = forward.cross(right, Vector3d())

        // TODO: I don't think this is correct
        val scaleCompensation = (physShip.transform.shipToWorldScaling.x()).pow(2.0)

        // Damp rotation the player isn't controlling
        if (xRot == 0.0) torque.fma(-pitchRate * strength * 0.8 * scaleCompensation, right)
        if (yRot == 0.0) torque.fma(yawRate * strength * 0.8 * scaleCompensation, yawAxis)
        if (roll == 0.0) torque.fma(-rollRate * strength * 0.8 * scaleCompensation, forward)

        physShip.applyModelTorque(torque)
    }

    override fun nextName(dir: Direction?): String {
        return "Gyroscope ${blocks.values.size}"
    }


    /*companion object {

        @OptIn(GameTickOnly::class)
        fun getOrCreate(ship: LoadedServerShip): GyroControl {
            var attach = ship.getAttachment(GyroControl::class.java)
            if (attach == null) {
                attach = GyroControl()
                ship.setAttachment(attach)
            }
            return attach
        }
    }*/
}