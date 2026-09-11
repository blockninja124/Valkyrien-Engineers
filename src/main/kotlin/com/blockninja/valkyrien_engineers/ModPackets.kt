package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.packets.ControlSeatInputPacket
import org.valkyrienskies.mod.common.vsCore

object ModPackets {
    fun register() = with(vsCore.simplePacketNetworking) {
        ControlSeatInputPacket::class.register()
    }

    fun registerHandlers() = with(vsCore.simplePacketNetworking) {
        ControlSeatInputPacket::class.registerServerHandler { driving, iPlayer ->
            println(driving)
            /*val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val seat = player.vehicle as? ShipMountingEntity
                ?: return@registerServerHandler
            if (seat.isController) {
                val ship = seat.level().getLoadedShipManagingPos(seat.blockPosition()) as? LoadedServerShip
                    ?: return@registerServerHandler

                val attachment: SeatedControllingPlayer = ship.getAttachment<SeatedControllingPlayer>()
                    ?: SeatedControllingPlayer(seat.direction.opposite).apply { ship.setAttachment(this) }

                attachment.forwardImpulse = driving.impulse.z
                attachment.leftImpulse = driving.impulse.x
                attachment.upImpulse = driving.impulse.y
                attachment.sprintOn = driving.sprint
            }*/
        }
    }
}