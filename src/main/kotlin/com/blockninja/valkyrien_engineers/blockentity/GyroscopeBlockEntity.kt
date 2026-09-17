package com.blockninja.valkyrien_engineers.blockentity

import com.blockninja.valkyrien_engineers.ModBlockEntities
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.modules.GyroModule
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.valkyrienskies.mod.common.getLoadedShipManagingPos

class GyroscopeBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(ModBlockEntities.GYROSCOPE.get(), pos, state), UpdatedFromControlPanel<GyroModule.GyroData> {

    private val module: GyroModule?
        get() {
            val level = this.level as? ServerLevel ?: return null
            val ship = level.getLoadedShipManagingPos(blockPos) ?: return null
            return MasterAttachment.getOrCreate(ship).gyroscopes
        }

    var name: String = ""
        set(value) {
            field = value
            onDataChanged()
        }

    var override: Int = 0
        set(value) {
            field = value
            onDataChanged()
        }

    override fun onLoad() {
        super.onLoad()
        if (level is ServerLevel && name.isEmpty()) {
            name = module?.nextName() ?: ""
        }
        onDataChanged()
    }

    override fun setRemoved() {
        // Both block breaking and chunk unloading
        module?.blocks?.remove(blockPos.asLong())
        super.setRemoved()
    }

    fun onDataChanged() {
        setChanged()
        module?.blocks[blockPos.asLong()] = GyroModule.GyroData(name, override)
    }

    override fun saveAdditional(tag: CompoundTag) {
        super.saveAdditional(tag)

        tag.putString("name", name)
        tag.putInt("override", override)
    }

    override fun load(tag: CompoundTag) {
        super.load(tag)

        if (tag.contains("name")) {
            name = tag.getString("name")
        }
        if (tag.contains("override")) {
            override = tag.getInt("override")
        }
    }

    override fun updateFrom(newData: GyroModule.GyroData) {
        name = newData.name
        override = newData.override
    }
}
