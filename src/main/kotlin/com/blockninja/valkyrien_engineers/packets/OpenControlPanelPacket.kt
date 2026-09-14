package com.blockninja.valkyrien_engineers.packets

import net.minecraft.core.BlockPos
import org.valkyrienskies.core.impl.networking.simple.SimplePacket

data class OpenControlPanelPacket(
    val gyros: List<Long>
): SimplePacket