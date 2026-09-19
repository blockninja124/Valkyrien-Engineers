package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.blockentity.ShortThrusterBlockEntity
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class ShortThruster(properties: Properties) : DirectionalBlock(properties), EntityBlock {
    init {
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH))
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity =
        ShortThrusterBlockEntity(pos, state)

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState {
        var direction = context.nearestLookingDirection.opposite
        if (context.player?.isShiftKeyDown ?: false) {
            direction = direction.opposite
        }
        return defaultBlockState().setValue(FACING, direction)
    }
}
