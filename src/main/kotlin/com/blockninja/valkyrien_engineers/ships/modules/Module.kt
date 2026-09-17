package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.Module.BaseData
import net.minecraft.core.Direction
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.world.PhysLevel

typealias ControlBlockData = BaseData

abstract class Module<T : Module.BaseData>() {

    open class BaseData(val id: String, var name: String)

    val blocks: MutableMap<Long, T> = mutableMapOf()

    abstract fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel)
    abstract fun nextName(dir: Direction? = null): String
}