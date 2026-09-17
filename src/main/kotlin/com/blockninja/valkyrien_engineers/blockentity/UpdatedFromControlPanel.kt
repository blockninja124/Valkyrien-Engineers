package com.blockninja.valkyrien_engineers.blockentity

import com.blockninja.valkyrien_engineers.ships.modules.Module
import kotlin.reflect.KClass

interface UpdatedFromControlPanel<T : Module.BaseData> {
    fun updateFrom(newData: T)

    @Suppress("UNCHECKED_CAST")
    fun updateFromUnsafe(newData: Module.BaseData) {
        updateFrom(newData as T)
    }
}