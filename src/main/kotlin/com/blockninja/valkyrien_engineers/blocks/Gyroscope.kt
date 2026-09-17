package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.blockentity.GyroscopeBlockEntity
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.GyroModule
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class Gyroscope: Block(Properties.of()), EntityBlock {
    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
        GyroscopeBlockEntity(pos, state)

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        val attach = MasterAttachment.getOrCreate(ship)
        attach.gyroscopes.blocks[pos.asLong()] = GyroModule.GyroData(attach.gyroscopes.nextName(), 0)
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
        MasterAttachment.getOrCreate(ship).gyroscopes.blocks.remove(pos.asLong())
    }
}