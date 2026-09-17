package com.blockninja.valkyrien_engineers.blockentity

import com.blockninja.valkyrien_engineers.ModBlockEntities
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class GyroscopeBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(ModBlockEntities.GYROSCOPE.get(), pos, state) {

    var name: String = ""
    var override: Int = 0

    init {
        if (level is ServerLevel) {
            val ship = (level as ServerLevel).getLoadedShipManagingPos(pos)
            if (ship != null) {
                MasterAttachment.getOrCreate(ship)
            }
        }
    }
}
