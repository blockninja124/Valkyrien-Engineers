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
class GyroControl: ShipPhysicsListener {
    @Volatile
    var xRot = 0.0
    @Volatile
    var yRot = 0.0

    // TODO: available_gyros
    //@Volatile
    //var available_thrusters: MutableMap<Direction, MutableSet<Long>> = mutableMapOf()

    @OptIn(PhysTickOnly::class)
    override fun physTick(physShip: PhysShip, physLevel: PhysLevel) {
        println(xRot)
        println(yRot)

        physShip.applyModelTorque(Vector3d(0.0, yRot*10*physShip.mass, xRot*10*physShip.mass))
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