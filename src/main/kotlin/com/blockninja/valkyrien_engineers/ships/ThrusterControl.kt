package com.blockninja.valkyrien_engineers.ships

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
import org.valkyrienskies.mod.common.util.toJOMLD

@OptIn(VsBeta::class)
class ThrusterControl: ShipPhysicsListener {
    @Volatile
    var input = Vector3d()
    @Volatile
    var available_thrusters: MutableMap<Direction, MutableSet<Long>> = mutableMapOf()

    @Volatile
    var dampeners = true

    /**
     * The "forward direction" of the ship in model space
     */
    @Volatile
    var forward_dir: Vector3dc = Vector3d()

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        val input = this.input

        // (x = left, y = up, z = forward) -> model space, using forward_dir
        val modelInput = toModelSpace(input) ?: Vector3d()

        val demand = Vector3d(modelInput)

        if (dampeners) {
            val dampDemand = dampingDemand(physShip, physLevel.aerodynamicUtils.getAtmosphereForDimension(physLevel.dimension).third)
            // Only dampen along model axes that we aren't sending inputs to
            if (modelInput.x == 0.0) demand.x = dampDemand.x
            if (modelInput.y == 0.0) demand.y = dampDemand.y
            if (modelInput.z == 0.0) demand.z = dampDemand.z
        }

        if (demand.lengthSquared() == 0.0) return

        applyThrust(physShip, demand)
    }

    /**
     * Calculates the throttle needed to make the ships worldspace velocity 0 +
     * cancel gravity that will be applied next tick
     *
     * Result is in modelspace
     */
    private fun dampingDemand(physShip: PhysShip, gravity: Double): Vector3d {
        val thrusterCount = available_thrusters.values.sumOf { it.size }
        if (thrusterCount == 0) return Vector3d()

        val mass = physShip.mass
        if (mass <= 0.0) return Vector3d()

        val needed = Vector3d(physShip.velocity)
            .mul(-mass)
            .fma(mass * gravity, Vector3d(0.0, 1.0, 0.0))

        val neededModel = physShip.worldToShip.transformDirection(needed, Vector3d())

        return Vector3d(
            neededModel.x / THRUSTER_STRENGTH,
            neededModel.y / THRUSTER_STRENGTH,
            neededModel.z / THRUSTER_STRENGTH,
        )
    }

    // Schizo but it works
    private fun applyThrust(physShip: PhysShip, demand: Vector3dc) {
        available_thrusters.forEach { (dir, thrusters) ->
            if (thrusters.isEmpty()) return@forEach

            val dirVec = dir.normal.toJOMLD()

            // The part of the demand this direction can push towards
            var amount = dirVec.dot(demand)
            if (amount <= 0.0) return@forEach

            amount = amount.coerceAtMost(thrusters.size.toDouble())

            // Run as many thrusters as possible at full strength, then the last one partial strength
            // TODO: Make it average out the thrust for tidier thruster plumes
            val fullThrusters = amount.toInt()
            if (fullThrusters > 0) {
                val fullForce = Vector3d(dirVec).mul(THRUSTER_STRENGTH)
                repeat(fullThrusters) { physShip.applyModelForce(fullForce) }
            }

            val remainder = amount - fullThrusters
            if (remainder > 0.0) {
                physShip.applyModelForce(Vector3d(dirVec).mul(remainder * THRUSTER_STRENGTH))
            }
        }
    }

    private fun toModelSpace(input: Vector3dc): Vector3d? {
        val forward = Vector3d(forward_dir)
        if (forward.lengthSquared() < 1e-6) return null
        forward.normalize()

        val up = Vector3d(0.0, 1.0, 0.0)
        val right = forward.cross(up, Vector3d())
        if (right.lengthSquared() < 1e-6) return null
        right.normalize()

        return Vector3d(right).mul(-input.x())
            .fma(input.y(), up)
            .fma(input.z(), forward)
    }


    companion object {
        // TODO: Make config?
        const val THRUSTER_STRENGTH = 300000.0

        @OptIn(GameTickOnly::class)
        fun getOrCreate(ship: LoadedServerShip): ThrusterControl {
            var attach = ship.getAttachment(ThrusterControl::class.java)
            if (attach == null) {
                attach = ThrusterControl()
                ship.setAttachment(attach)
            }
            return attach
        }
    }
}
