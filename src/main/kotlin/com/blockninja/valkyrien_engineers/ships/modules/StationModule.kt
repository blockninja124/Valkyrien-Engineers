package com.blockninja.valkyrien_engineers.ships.modules

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.Direction
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel

class StationModule() : Module<StationModule.StationData>() {
    var isStation: Boolean = false

    @OptIn(PhysTickOnly::class)
    override fun physTick(
        master: MasterAttachment,
        physShip: PhysShip,
        physLevel: PhysLevel
    ) {
        if (isStation) {
            physShip.isStatic = true
        }
    }

    // Doesn't matter, anchor blocks aren't in terminal
    override fun nextName(dir: Direction?): String {
        return ""
    }
    class StationData(name: String): BaseData("valkyrien_engineers:anchor", name)

}