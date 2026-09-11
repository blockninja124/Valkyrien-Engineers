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
    var available_thrusters: MutableMap<Direction, MutableList<BlockPos>> = mutableMapOf()

    @OptIn(PhysTickOnly::class)
    override fun physTick(
        physShip: PhysShip,
        physLevel: PhysLevel
    ) {
        val dir = Direction.getNearest(input.x, input.y, input.z)
        val thrust = available_thrusters.getOrDefault(dir, listOf())
        thrust.forEach {
            physShip.applyModelForce(dir.normal.multiply(30000).toJOMLD(), it.center.toJOML())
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