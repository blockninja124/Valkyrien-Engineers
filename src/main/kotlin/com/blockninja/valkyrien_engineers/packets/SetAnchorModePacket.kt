package com.blockninja.valkyrien_engineers.packets

import com.blockninja.valkyrien_engineers.blocks.Anchor
import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import net.minecraft.core.BlockPos
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

// Client -> Server
data class SetAnchorModePacket(
    val newMode: Anchor.AnchorMode
): SimplePacket