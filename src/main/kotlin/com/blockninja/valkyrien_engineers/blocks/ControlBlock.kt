package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.ModEntities
import com.blockninja.valkyrien_engineers.ships.GyroControl
import com.blockninja.valkyrien_engineers.ships.ThrusterControl
import net.minecraft.commands.arguments.EntityAnchorArgument
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.BlockHitResult
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.util.x
import org.valkyrienskies.core.util.y
import org.valkyrienskies.core.util.z
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.getShipManagingPos
import org.valkyrienskies.mod.common.util.toDoubles
import org.valkyrienskies.mod.common.util.toJOMLD
import org.valkyrienskies.mod.common.util.toMinecraft

class ControlBlock(): HorizontalDirectionalBlock(
        Properties.of().strength(1.0f, 120.0f).sound(SoundType.WOOL)
    ) {

    init {
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH))
    }

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        GyroControl.getOrCreate(ship).forward_dir = state.getValue(FACING).normal.toJOMLD()
        ThrusterControl.getOrCreate(ship).forward_dir = state.getValue(FACING).opposite.normal.toJOMLD()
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
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)

    @Deprecated("Deprecated in Java")
    override fun rotate(state: BlockState, rotation: Rotation): BlockState =
        state.setValue(FACING, rotation.rotate(state.getValue(FACING)))

    @Deprecated("Deprecated in Java")
    override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    @Deprecated("Deprecated in Java")
    override fun use(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        blockHitResult: BlockHitResult
    ): InteractionResult {
        if (level.isClientSide) return InteractionResult.SUCCESS
        val facing = state.getValue(FACING)
        val seatEntity = ModEntities.CONTROL_SEAT.get().create(level)!!.apply {
            val seatEntityPos: Vector3dc = Vector3d(pos.x + .5, pos.y.toDouble(), pos.z + .5)
            moveTo(seatEntityPos.x, seatEntityPos.y, seatEntityPos.z)
            lookAt(
                EntityAnchorArgument.Anchor.EYES,
                state.getValue(FACING).normal.toDoubles().add(position())
            )
        }

        level.addFreshEntity(seatEntity)


        val direction = level.getShipManagingPos(pos)?.shipToWorld?.transformDirection(facing.opposite.normal.toJOMLD()) ?: facing.opposite.normal.toJOMLD()
        val lookPos = player.eyePosition.add(direction.toMinecraft())
        player.lookAt(EntityAnchorArgument.Anchor.EYES, lookPos)

        player.startRiding(seatEntity)

        return InteractionResult.CONSUME
    }
}
