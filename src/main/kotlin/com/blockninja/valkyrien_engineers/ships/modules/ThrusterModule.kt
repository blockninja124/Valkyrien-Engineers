package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.Direction
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel
import org.valkyrienskies.core.internal.ships.VsiPhysShip
import org.valkyrienskies.mod.common.util.toJOMLD
import kotlin.math.pow

@OptIn(VsBeta::class)
class ThrusterModule() : Module<ThrusterModule.ThrusterData>() {

    class ThrusterData(name: String, var direction: Direction, @VisibleInControlPanel(max = THRUSTER_STRENGTH / 100) var override: Double): BaseData("valkyrien_engineers:thruster", name)

    @Volatile
    var input = Vector3d()

    @OptIn(PhysTickOnly::class)
    override fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel) {
        val input = this.input

        // (x = left, y = up, z = forward) -> model space, using forward_dir
        val modelInput = toModelSpace(master, input) ?: Vector3d()

        // Is there a less ugly way to do this
        val demand = Vector3d(
            modelInput.x * activeThrusterCount(if (modelInput.x > 0.0) Direction.EAST else Direction.WEST),
            modelInput.y * activeThrusterCount(if (modelInput.y > 0.0) Direction.UP else Direction.DOWN),
            modelInput.z * activeThrusterCount(if (modelInput.z > 0.0) Direction.SOUTH else Direction.NORTH),
        )

        if (master.dampeners) {
            val dampDemand = dampingDemand(physShip, physLevel.aerodynamicUtils.getAtmosphereForDimension(physLevel.dimension).third)
            // Only dampen along model axes that we aren't sending inputs to
            if (modelInput.x == 0.0) demand.x = dampDemand.x
            if (modelInput.y == 0.0) demand.y = dampDemand.y
            if (modelInput.z == 0.0) demand.z = dampDemand.z
        }

        if (demand.lengthSquared() == 0.0) return

        applyThrust(physShip, demand)
    }

    private fun activeThrusterCount(dir: Direction): Int =
        blocks.values.count { it.direction == dir && it.override == 0.0 }

    /**
     * Calculates the throttle needed to make the ships worldspace velocity 0 +
     * cancel gravity that will be applied next tick
     *
     * Result is in modelspace
     */
    private fun dampingDemand(physShip: PhysShip, gravity: Double): Vector3d {
        val thrusterCount = blocks.keys.count()
        if (thrusterCount == 0) return Vector3d()

        val mass = physShip.mass
        if (mass <= 0.0) return Vector3d()

        val scaleCompensation = (1 / physShip.transform.shipToWorldScaling.x()).pow(2.0)

        val needed = Vector3d(physShip.velocity)
            .mul(-mass)
            .fma(mass * gravity, Vector3d(0.0, 1.0, 0.0))
            .mul(scaleCompensation)

        val neededModel = physShip.worldToShip.transformDirection(needed, Vector3d())

        return Vector3d(
            neededModel.x / THRUSTER_STRENGTH,
            neededModel.y / THRUSTER_STRENGTH,
            neededModel.z / THRUSTER_STRENGTH,
        )
    }

    // Schizo but it works
    private fun applyThrust(physShip: PhysShip, demand: Vector3dc) {
        val byDirection = blocks.entries
            .groupBy({ it.value.direction }) { it.key to it.value }
            .toMutableMap()



        byDirection.forEach { (dir, thrusters) ->
            val activeThrusters = thrusters.filter { (lng, data) -> data.override == 0.0 }
            val overrideThrusters = thrusters.filter { (lng, data) -> data.override != 0.0 }

            if (overrideThrusters.isNotEmpty()) {
                overrideThrusters.forEach {
                    physShip.applyModelForce(dir.normal.toJOMLD().mul((it.second.override * 100).coerceIn(0.0, THRUSTER_STRENGTH)))
                }
            }

            if (activeThrusters.isEmpty()) return@forEach

            val dirVec = dir.normal.toJOMLD()


            // The part of the demand this direction can push towards
            var amount = dirVec.dot(demand)
            if (amount <= 0.0) return@forEach

            amount = amount.coerceAtMost(activeThrusters.size.toDouble())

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

    private fun toModelSpace(master: MasterAttachment, input: Vector3dc): Vector3d? {
        val forward = Vector3d(master.forward_dir.negate(Vector3d()))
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

    override fun nextName(dir: Direction?): String {
        return "Thruster ${blocks.values.size} [$dir]"
    }


    companion object {
        // TODO: Make config?
        const val THRUSTER_STRENGTH = 300000.0
    }
}