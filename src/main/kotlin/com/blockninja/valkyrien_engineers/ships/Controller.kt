package com.blockninja.valkyrien_engineers.ships

import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.world.PhysLevel

abstract class Controller(val master: MasterAttachment) {
    abstract fun physTick(physShip: PhysShip, physLevel: PhysLevel)
}