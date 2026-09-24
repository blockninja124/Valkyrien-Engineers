package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.Direction
import org.joml.Vector3d
import org.joml.Vector3dc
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

        var forward: Vector3dc = Vector3d(master.forward_dir)
        if (forward.lengthSquared() < 1e-6) return
        forward = forward.normalize(Vector3d())

        // Yaw spins about model up, pitch about the axis perpendicular to forward and up.
        val up: Vector3dc = Vector3d(0.0, 1.0, 0.0)
        var right: Vector3dc = forward.cross(up, Vector3d())
        if (right.lengthSquared() < 1e-6) return
        right = right.normalize(Vector3d())

        // The velocity of the ship in Model space axis
        val omega = physShip.transform.shipToWorldRotation.transformInverse(Vector3d(physShip.angularVelocity))
        val pitchRate =  omega.dot(right)
        val yawRate   = -omega.dot(forward.cross(right, Vector3d()))
        val rollRate  =  omega.dot(forward)
        //println("pyr:")
        //println(pitchRate)
        //println(yawRate)
        //println(rollRate)
        //println("---")

        // Max torque the gyros can output
        val maxTorque = blocks.values.sumOf { data -> (data.strength * 10000) }.toDouble()
        if (maxTorque <= 0.0) return

        // momentOfInertia already has scale^5 applied, and applyModelTorque applies scale^5 again
        val scale = physShip.transform.shipToWorldScaling.x()
        val scaleCompensation = 1.0 / scale.pow(5.0)

        // Mouse input controls target turn rate. When mouse stops, target is 0, and gyro slows down
        val targetPitch =  xRot * MOUSE_SPIN_RATE
        val targetYaw   = -yRot * MOUSE_SPIN_RATE
        val targetRoll  = -roll * ROLL_RATE

        // Angular acceleration needed to reach the target rate within RESPONSE_TIME
        val angularAccel = Vector3d(right).mul((targetPitch - pitchRate) / RESPONSE_TIME)
            .fma((targetYaw - yawRate) / RESPONSE_TIME, up)
            .fma((targetRoll - rollRate) / RESPONSE_TIME, forward)

        // Scale by inertia so the response feels the same regardless of ship size, limited by gyro strength
        val torque = physShip.momentOfInertia.transform(angularAccel, Vector3d()).mul(scaleCompensation)
        if (torque.length() > maxTorque) torque.normalize(maxTorque)

        physShip.applyModelTorque(torque)
    }

    companion object {
        // Mouse moved x pixels per tick -> radians per second. Vanilla has 0.15 degrees per pixel, so we do the same
        private val MOUSE_SPIN_RATE = Math.toRadians(0.15) * 20.0
        // Radians per second of roll when roll is active (roll is on/off, no pixel amounts, so it needs to be a bit stronger than the mouse)
        private const val ROLL_RATE = 2.0
        // Idk, does something
        private const val RESPONSE_TIME = 0.08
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