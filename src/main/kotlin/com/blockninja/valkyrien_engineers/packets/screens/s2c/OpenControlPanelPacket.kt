package com.blockninja.valkyrien_engineers.packets.screens.s2c

import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenControlPanelPacket(
    val shipId: ShipId,
    val blocks: Map<Long, ControlBlockData>
): SimplePacket