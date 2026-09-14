package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.Module
import org.joml.Vector3d
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel

@OptIn(VsBeta::class)
class BatteryModule() : Module() {

    @Volatile
    var maxOut: MutableMap<Long, Int> = mutableMapOf()

    @OptIn(PhysTickOnly::class)
    override fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel) {

    }
}