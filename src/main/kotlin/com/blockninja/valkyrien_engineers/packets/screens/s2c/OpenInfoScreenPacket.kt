package com.blockninja.valkyrien_engineers.packets.screens.s2c

import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenInfoScreenPacket(
    val shipId: ShipId,
    val shipData: ShipInfoData
): SimplePacket {
    data class ShipInfoData(val slug: String, val volume: Int, val weight: Double, val static: Boolean)
}