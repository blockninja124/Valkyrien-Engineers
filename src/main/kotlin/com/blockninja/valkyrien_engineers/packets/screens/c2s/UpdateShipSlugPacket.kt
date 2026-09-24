package com.blockninja.valkyrien_engineers.packets.screens.c2s

import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class UpdateShipSlugPacket(
    val shipId: ShipId,
    val newSlug: String
): SimplePacket