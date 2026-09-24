package com.blockninja.valkyrien_engineers.packets.controls

import org.joml.Vector3f
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

// Client -> Server
data class ControlSeatInputPacket(
    val impulse: Vector3f,
    // -1 = left, 1 = right
    val roll: Float,
    val sprint: Boolean
) : SimplePacket