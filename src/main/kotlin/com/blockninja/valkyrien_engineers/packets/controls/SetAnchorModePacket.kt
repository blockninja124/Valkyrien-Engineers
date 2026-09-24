package com.blockninja.valkyrien_engineers.packets.controls

import com.blockninja.valkyrien_engineers.blocks.Anchor
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

// Client -> Server
data class SetAnchorModePacket(
    val newMode: Anchor.AnchorMode
): SimplePacket