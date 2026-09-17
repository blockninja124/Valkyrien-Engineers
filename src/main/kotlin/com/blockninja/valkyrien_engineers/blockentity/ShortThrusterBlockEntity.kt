package com.blockninja.valkyrien_engineers.blockentity

import com.blockninja.valkyrien_engineers.ModBlockEntities
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

class ShortThrusterBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(ModBlockEntities.SHORT_THRUSTER.get(), pos, state)
