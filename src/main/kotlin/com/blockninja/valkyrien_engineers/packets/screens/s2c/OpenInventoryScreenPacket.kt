package com.blockninja.valkyrien_engineers.packets.screens.s2c

import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenInventoryScreenPacket(
    val shipId: ShipId,
    val data: Boolean
): SimplePacket {

}