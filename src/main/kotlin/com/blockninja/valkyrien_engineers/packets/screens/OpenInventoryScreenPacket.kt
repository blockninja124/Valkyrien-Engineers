package com.blockninja.valkyrien_engineers.packets.screens

import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.game.ships.ShipData
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenInventoryScreenPacket(
    val shipId: ShipId,
    val data: Boolean
): SimplePacket {

}