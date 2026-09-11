package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.ships.GyroControl
import com.blockninja.valkyrien_engineers.ships.ShipControl
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock.FACING
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class GyroBlock: Block(Properties.of()) {
    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        GyroControl.getOrCreate(ship).gyro_count += 1
    }

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        GyroControl.getOrCreate(ship).gyro_count -= 1
    }
}