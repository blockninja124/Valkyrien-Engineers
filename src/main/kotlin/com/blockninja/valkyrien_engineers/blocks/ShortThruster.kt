package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.ships.ShipControl
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class ShortThruster(properties: Properties) : Block(properties) {
    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        ShipControl.getOrCreate(ship).available_thrusters.getOrPut(Direction.UP) {
            mutableListOf()
        }.add(pos)
    }

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {

    }
}