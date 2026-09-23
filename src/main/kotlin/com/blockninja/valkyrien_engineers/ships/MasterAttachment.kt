package com.blockninja.valkyrien_engineers.ships

import com.blockninja.valkyrien_engineers.ships.modules.BatteryModule
import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import com.blockninja.valkyrien_engineers.ships.modules.GyroModule
import com.blockninja.valkyrien_engineers.ships.modules.StationModule
import com.blockninja.valkyrien_engineers.ships.modules.ThrusterModule
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.ships.ShipPhysicsListener
import org.valkyrienskies.core.api.util.GameTickOnly
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel

@OptIn(VsBeta::class)
class MasterAttachment: ShipPhysicsListener {
    val gyroscopes = GyroModule()
    val thrusters = ThrusterModule()
    val batteries = BatteryModule()
    val station = StationModule()

    /**
     * The "forward direction" of the ship in model space
     */
    @Volatile
    var forward_dir: Vector3dc = Vector3d()

    @Volatile
    var dampeners = true

    @OptIn(PhysTickOnly::class)
    override fun physTick(
        physShip: PhysShip,
        physLevel: PhysLevel
    ) {
        gyroscopes.physTick(this, physShip, physLevel)
        thrusters.physTick(this, physShip, physLevel)
        batteries.physTick(this, physShip, physLevel)
        station.physTick(this, physShip, physLevel)
    }

    fun getControlBlocks(): Map<Long, ControlBlockData> {
        val map = mutableMapOf<Long, ControlBlockData>()

        map.putAll(gyroscopes.blocks)
        map.putAll(thrusters.blocks)
        map.putAll(batteries.blocks)
        /*gyroscopes.gyros.forEach { l ->
            map[l] = ControlBlockData("valkyrien_engineers:gyroscope", "Gyroscope")
        }*/

        /*thrusters.available_thrusters.forEach { (key, value) ->
            value.forEach { l ->
                map[l] = ControlBlockData("valkyrien_engineers:thruster", "Thruster [$key]")
            }
        }*/

        return map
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