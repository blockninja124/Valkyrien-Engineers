package com.blockninja.valkyrien_engineers.blockentities

import com.blockninja.valkyrien_engineers.ships.modules.Module

interface UpdatedFromControlPanel<T : Module.BaseData> {
    fun updateFrom(newData: T)

    @Suppress("UNCHECKED_CAST")
    fun updateFromUnsafe(newData: Module.BaseData) {
        updateFrom(newData as T)
    }
}