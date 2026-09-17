package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.Module.BaseData
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import net.minecraft.core.Direction
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.world.PhysLevel

typealias ControlBlockData = BaseData

abstract class Module<T : BaseData>() {

    // Make sure subclass info gets sent across network
    // with the OpenControlPanelPacket
    @JsonTypeInfo(
        use = JsonTypeInfo.Id.CLASS,
        include = JsonTypeInfo.As.PROPERTY,
        property = "@class"
    )
    open class BaseData(val id: String, @VisibleInControlPanel var name: String)

    val blocks: MutableMap<Long, T> = mutableMapOf()

    abstract fun physTick(master: MasterAttachment, physShip: PhysShip, physLevel: PhysLevel)
    abstract fun nextName(dir: Direction? = null): String
}