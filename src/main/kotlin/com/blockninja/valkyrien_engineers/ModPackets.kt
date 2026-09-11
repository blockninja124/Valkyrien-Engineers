package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.entity.ControlSeatEntity
import com.blockninja.valkyrien_engineers.mixin.accessor.CameraAccessor
import com.blockninja.valkyrien_engineers.packets.ControlSeatInputPacket
import com.blockninja.valkyrien_engineers.packets.ControlSeatMousePacket
import com.blockninja.valkyrien_engineers.ships.GyroControl
import com.blockninja.valkyrien_engineers.ships.ShipControl
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.getShipManagingPos
import org.valkyrienskies.mod.common.util.EntityDraggingInformation
import org.valkyrienskies.mod.common.util.IEntityDraggingInformationProvider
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

            ShipControl.getOrCreate(ship).input = Vector3d(driving.impulse)

            // Roll is bundled with thruster input, but is actually for gyro control
            GyroControl.getOrCreate(ship).roll = driving.roll.toDouble()
        }

        ControlSeatMousePacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val seat = player.vehicle as? ControlSeatEntity
                ?: return@registerServerHandler

            val ship = seat.level().getLoadedShipManagingPos(seat.blockPosition()) as? LoadedServerShip
                ?: return@registerServerHandler

            val attachment = GyroControl.getOrCreate(ship)
            attachment.xRot = packet.xRot
            attachment.yRot = packet.yRot

            //attachment.input = Vector3d(driving.impulse)

        }
    }
}