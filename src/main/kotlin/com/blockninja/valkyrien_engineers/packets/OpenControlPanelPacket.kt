package com.blockninja.valkyrien_engineers.packets

import com.blockninja.valkyrien_engineers.client.screen.ControlBlockData
import net.minecraft.core.BlockPos
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenControlPanelPacket(
    val blocks: Map<Long, ControlBlockData>
): SimplePacket