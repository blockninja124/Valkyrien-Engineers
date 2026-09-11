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
class ShipControl: ShipPhysicsListener {
    @Volatile
    var input = Vector3d()
    @Volatile
    var available_thrusters: MutableMap<Direction, MutableSet<Long>> = mutableMapOf()

    /**
     * The "forward direction" of the ship in model space
     */
    @Volatile
    var forward_dir: Vector3dc = Vector3d()

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        val input = this.input
        if (input.lengthSquared() == 0.0) return

        // (x = left, y = up, z = forward)
        // make it into model_space using forward_dir
        val modelInput = toModelSpace(input) ?: return

        available_thrusters.forEach { (dir, thrusters) ->
            val dirVec = dir.normal.toJOMLD()
            val amount = dirVec.dot(modelInput)
            if (amount <= 0.0) return@forEach
            val force = Vector3d(dirVec).mul(amount * 30000.0)
            repeat(thrusters.size) { physShip.applyModelForce(force) }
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
        @OptIn(GameTickOnly::class)
        fun getOrCreate(ship: LoadedServerShip): ShipControl {
            var attach = ship.getAttachment(ShipControl::class.java)
            if (attach == null) {
                attach = ShipControl()
                ship.setAttachment(attach)
            }
            return attach
        }
    }
}