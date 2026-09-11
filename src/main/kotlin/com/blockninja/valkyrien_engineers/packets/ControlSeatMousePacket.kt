package com.blockninja.valkyrien_engineers.packets

import org.joml.Vector3f
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

// Client -> Server
data class ControlSeatMousePacket(
    val xRot: Double,
    val yRot: Double
) : SimplePacket