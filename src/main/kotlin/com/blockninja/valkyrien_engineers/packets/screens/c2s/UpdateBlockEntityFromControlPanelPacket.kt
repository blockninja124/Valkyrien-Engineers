package com.blockninja.valkyrien_engineers.packets.screens.c2s

import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

// client -> server
// NOT TO BE TRUSTED
data class UpdateBlockEntityFromControlPanelPacket(
    val position: Long,
    val newData: ControlBlockData
): SimplePacket