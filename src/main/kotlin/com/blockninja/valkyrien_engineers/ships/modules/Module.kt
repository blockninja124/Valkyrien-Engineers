package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.world.PhysLevel

abstract class Module() {
    abstract fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel)
}