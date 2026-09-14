package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.packets.OpenControlPanelPacket
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.core.Direction
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.AttachFace
import net.minecraft.world.level.BlockGetter
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.playerWrapper
import org.valkyrienskies.mod.common.vsCore

class ControlPanel() : FaceAttachedHorizontalDirectionalBlock(
    Properties.of().strength(1.0f, 120.0f).sound(SoundType.METAL).noCollission()
) {

    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(FACE, AttachFace.WALL)
                .setValue(FACING, Direction.NORTH)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACE, FACING)
    }

    override fun getShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape = when (state.getValue(FACE)) {
        AttachFace.FLOOR -> when (state.getValue(FACING).axis) {
            Direction.Axis.X -> FLOOR_X
            else -> FLOOR_Z
        }
        AttachFace.CEILING -> when (state.getValue(FACING).axis) {
            Direction.Axis.X -> CEILING_X
            else -> CEILING_Z
        }
        else -> when (state.getValue(FACING)) {
            Direction.NORTH -> WALL_NORTH
            Direction.SOUTH -> WALL_SOUTH
            Direction.WEST -> WALL_WEST
            else -> WALL_EAST
        }
    }

    @Deprecated("Deprecated in Java")
    override fun use(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        blockHitResult: BlockHitResult
    ): InteractionResult {
        if (level !is ServerLevel) return InteractionResult.SUCCESS
        val ship = level.getLoadedShipManagingPos(pos) ?: return InteractionResult.FAIL


        with (vsCore.simplePacketNetworking) {
            OpenControlPanelPacket(MasterAttachment.getOrCreate(ship).gyroscopes.gyros.toList()).sendToClient(player.playerWrapper)

        }

        return InteractionResult.SUCCESS
    }

    override fun rotate(state: BlockState, rotation: Rotation): BlockState =
        state.setValue(FACING, rotation.rotate(state.getValue(FACING)))

    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    companion object {
        private val CEILING_X: VoxelShape = box(6.0, 14.0, 5.0, 10.0, 16.0, 11.0)
        private val CEILING_Z: VoxelShape = box(5.0, 14.0, 6.0, 11.0, 16.0, 10.0)
        private val FLOOR_X: VoxelShape = box(6.0, 0.0, 5.0, 10.0, 2.0, 11.0)
        private val FLOOR_Z: VoxelShape = box(5.0, 0.0, 6.0, 11.0, 2.0, 10.0)
        private val WALL_NORTH: VoxelShape = box(5.0, 6.0, 14.0, 11.0, 10.0, 16.0)
        private val WALL_SOUTH: VoxelShape = box(5.0, 6.0, 0.0, 11.0, 10.0, 2.0)
        private val WALL_WEST: VoxelShape = box(14.0, 6.0, 5.0, 16.0, 10.0, 11.0)
        private val WALL_EAST: VoxelShape = box(0.0, 6.0, 5.0, 2.0, 10.0, 11.0)
    }
}
