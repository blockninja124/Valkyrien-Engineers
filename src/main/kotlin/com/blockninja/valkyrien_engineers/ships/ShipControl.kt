package com.blockninja.valkyrien_engineers.ships

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import org.joml.Vector3d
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

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        val input = this.input
        if (input.lengthSquared() == 0.0) return

        available_thrusters.forEach { (dir, thrusters) ->
            val dirVec = dir.normal.toJOMLD()
            val amount = dirVec.dot(input)
            if (amount <= 0.0) return@forEach
            val force = Vector3d(dirVec).mul(amount * 30000.0)
            repeat(thrusters.size) { physShip.applyModelForce(force) }
        }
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