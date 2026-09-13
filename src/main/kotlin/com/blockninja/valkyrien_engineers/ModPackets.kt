package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.entity.ControlSeatEntity
import com.blockninja.valkyrien_engineers.packets.ControlSeatInputPacket
import com.blockninja.valkyrien_engineers.packets.ControlSeatMousePacket
import com.blockninja.valkyrien_engineers.ships.GyroControl
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.blockninja.valkyrien_engineers.ships.ThrusterControl
import net.minecraft.server.level.ServerPlayer
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.util.MinecraftPlayer
import org.valkyrienskies.mod.common.vsCore


object ModPackets {
    fun register() = with(vsCore.simplePacketNetworking) {
        ControlSeatInputPacket::class.register()
        ControlSeatMousePacket::class.register()
    }

    fun registerHandlers() = with(vsCore.simplePacketNetworking) {
        ControlSeatInputPacket::class.registerServerHandler { driving, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val seat = player.vehicle as? ControlSeatEntity
                ?: return@registerServerHandler

            val ship = seat.level().getLoadedShipManagingPos(seat.blockPosition()) as? LoadedServerShip
                ?: return@registerServerHandler

            MasterAttachment.getOrCreate(ship).thrusters.input = Vector3d(driving.impulse)

            // Roll is bundled with thruster input, but is actually for gyro control
            MasterAttachment.getOrCreate(ship).gyroscopes.roll = driving.roll.toDouble()
        }

        ControlSeatMousePacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val seat = player.vehicle as? ControlSeatEntity
                ?: return@registerServerHandler

            val ship = seat.level().getLoadedShipManagingPos(seat.blockPosition()) as? LoadedServerShip
                ?: return@registerServerHandler

            val attachment = MasterAttachment.getOrCreate(ship).gyroscopes
            attachment.xRot = packet.xRot
            attachment.yRot = packet.yRot

            //attachment.input = Vector3d(driving.impulse)

        }
    }
}