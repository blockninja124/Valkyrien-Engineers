package com.blockninja.valkyrien_engineers.blockentity

import com.blockninja.valkyrien_engineers.ModBlockEntities
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.GyroModule
import com.blockninja.valkyrien_engineers.ships.modules.ThrusterModule
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.DirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class ShortThrusterBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(ModBlockEntities.SHORT_THRUSTER.get(), pos, state), UpdatedFromControlPanel<ThrusterModule.ThrusterData> {

    private val module: ThrusterModule?
        get() {
            val level = this.level as? ServerLevel ?: return null
            val ship = level.getLoadedShipManagingPos(blockPos) ?: return null
            return MasterAttachment.getOrCreate(ship).thrusters
        }

    var name: String = ""
        set(value) {
            field = value
            onDataChanged()
        }

    var override: Double = 0.0
        set(value) {
            field = value
            onDataChanged()
        }

    val thrustDirection: Direction
        get() = blockState.getValue(DirectionalBlock.FACING).opposite

    override fun onLoad() {
        super.onLoad()

        if (level is ServerLevel && name.isEmpty()) {
            name = module?.nextName(thrustDirection) ?: ""
        }
        onDataChanged()
    }

    override fun setBlockState(state: BlockState) {
        super.setBlockState(state)

        // We got rotated, idiot
        onDataChanged()
    }

    override fun setRemoved() {
        module?.blocks?.remove(blockPos.asLong())
        super.setRemoved()
    }

    fun onDataChanged() {
        setChanged()
        module?.blocks[blockPos.asLong()] =
            ThrusterModule.ThrusterData(name, thrustDirection, override)
    }

    override fun saveAdditional(tag: CompoundTag) {
        super.saveAdditional(tag)
        tag.putString("name", name)
        tag.putDouble("override", override)
    }

    override fun load(tag: CompoundTag) {
        super.load(tag)

        if (tag.contains("name")) {
            name = tag.getString("name")
        }
        if (tag.contains("override")) {
            override = tag.getDouble("override")
        }
    }

    override fun updateFrom(newData: ThrusterModule.ThrusterData) {
        name = newData.name
        override = newData.override
    }
}
