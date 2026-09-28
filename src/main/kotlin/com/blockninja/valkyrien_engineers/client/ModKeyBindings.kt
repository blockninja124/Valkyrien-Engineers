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

    val controlPanel = KeyMapping(
        "key.$MOD_ID.control_panel",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_K,
        CATEGORY
    )

    val dampeners = KeyMapping(
        "key.$MOD_ID.dampeners",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_Z,
        CATEGORY
    )

    val freecam = KeyMapping(
        "key.$MOD_ID.freecam",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_LEFT_ALT,
        CATEGORY
    )

    val backcam = KeyMapping(
        "key.$MOD_ID.backcam",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_ESCAPE,
        CATEGORY
    )

    val anchor_mode = KeyMapping(
        "key.$MOD_ID.anchor_mode",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_G,
        CATEGORY
    )

    val pitchUp = KeyMapping(
        "key.$MOD_ID.pitch_up",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_UP,
        CATEGORY
    )

    val pitchDown = KeyMapping(
        "key.$MOD_ID.pitch_down",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_DOWN,
        CATEGORY
    )

    val yawLeft = KeyMapping(
        "key.$MOD_ID.yaw_left",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_LEFT,
        CATEGORY
    )

    val yawRight = KeyMapping(
        "key.$MOD_ID.yaw_right",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_RIGHT,
        CATEGORY
    )

    @JvmStatic
    fun register(event: RegisterKeyMappingsEvent) {
        event.register(rollLeft)
        event.register(rollRight)
        event.register(controlPanel)
        event.register(dampeners)
        event.register(freecam)
        event.register(backcam)
        event.register(anchor_mode)
        event.register(pitchUp)
        event.register(pitchDown)
        event.register(yawLeft)
        event.register(yawRight)
    }

    @JvmStatic
    fun conflictsWithRoll(mapping: KeyMapping): Boolean {
        if (mapping.isUnbound) return false
        return (!rollLeft.isUnbound && rollLeft.same(mapping)) ||
                (!rollRight.isUnbound && rollRight.same(mapping))
    }
}
