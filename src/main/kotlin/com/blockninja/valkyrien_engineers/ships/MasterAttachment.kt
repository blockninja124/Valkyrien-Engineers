package com.blockninja.valkyrien_engineers.ships

import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.ships.ShipPhysicsListener
import org.valkyrienskies.core.api.util.GameTickOnly
import org.valkyrienskies.core.api.world.PhysLevel

class MasterAttachment: ShipPhysicsListener {
    val gyroscopes = GyroControl(this)
    val thrusters = ThrusterControl(this)

    /**
     * The "forward direction" of the ship in model space
     */
    @Volatile
    var forward_dir: Vector3dc = Vector3d()

    @Volatile
    var dampeners = true

    override fun physTick(
        physShip: PhysShip,
        physLevel: PhysLevel
    ) {
        gyroscopes.physTick(physShip, physLevel)
        thrusters.physTick(physShip, physLevel)
    }

    companion object {
        @OptIn(GameTickOnly::class)
        fun getOrCreate(ship: LoadedServerShip): MasterAttachment {
            var attach = ship.getAttachment(MasterAttachment::class.java)
            if (attach == null) {
                attach = MasterAttachment()
                ship.setAttachment(attach)
            }
            return attach
        }
    }
}