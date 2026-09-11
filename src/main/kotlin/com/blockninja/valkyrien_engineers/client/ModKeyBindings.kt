package com.blockninja.valkyrien_engineers.client

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraftforge.client.event.RegisterKeyMappingsEvent
import net.minecraftforge.client.settings.KeyConflictContext
import org.lwjgl.glfw.GLFW

object ModKeyBindings {
    const val CATEGORY = "key.categories.$MOD_ID"

    val rollLeft = KeyMapping(
        "key.$MOD_ID.roll_left",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_Q,
        CATEGORY
    )

    val rollRight = KeyMapping(
        "key.$MOD_ID.roll_right",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_E,
        CATEGORY
    )

    @JvmStatic
    fun register(event: RegisterKeyMappingsEvent) {
        event.register(rollLeft)
        event.register(rollRight)
    }

    @JvmStatic
    fun conflictsWithRoll(mapping: KeyMapping): Boolean {
        if (mapping.isUnbound) return false
        return (!rollLeft.isUnbound && rollLeft.same(mapping)) ||
                (!rollRight.isUnbound && rollRight.same(mapping))
    }
}
