package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.blockentities.UpdatedFromControlPanel
import com.blockninja.valkyrien_engineers.client.screen.ControlPanelScreen
import com.blockninja.valkyrien_engineers.client.screen.ShipInfoScreen
import com.blockninja.valkyrien_engineers.client.screen.ShipInventoryScreen
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity
import com.blockninja.valkyrien_engineers.items.AnchorBlockItem
import com.blockninja.valkyrien_engineers.packets.controls.ControlSeatInputPacket
import com.blockninja.valkyrien_engineers.packets.controls.ControlSeatMousePacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenControlPanelPacket
import com.blockninja.valkyrien_engineers.packets.screens.c2s.RequestTriScreenPacket
import com.blockninja.valkyrien_engineers.packets.controls.SetAnchorModePacket
import com.blockninja.valkyrien_engineers.packets.controls.ToggleDampenersPacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenInfoScreenPacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenInventoryScreenPacket
import com.blockninja.valkyrien_engineers.packets.screens.c2s.UpdateBlockEntityFromControlPanelPacket
import com.blockninja.valkyrien_engineers.packets.screens.c2s.UpdateShipSlugPacket
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.shipObjectWorld
import org.valkyrienskies.mod.common.toWorldCoordinates
import org.valkyrienskies.mod.common.util.MinecraftPlayer
import org.valkyrienskies.mod.common.vsCore


object ModPackets {
    fun register() = with(vsCore.simplePacketNetworking) {
        ControlSeatInputPacket::class.register()
        ControlSeatMousePacket::class.register()
        OpenControlPanelPacket::class.register()
        UpdateBlockEntityFromControlPanelPacket::class.register()
        ToggleDampenersPacket::class.register()
        RequestTriScreenPacket::class.register()
        OpenInfoScreenPacket::class.register()
        OpenInventoryScreenPacket::class.register()
        SetAnchorModePacket::class.register()
        UpdateShipSlugPacket::class.register()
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

        ToggleDampenersPacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val seat = player.vehicle as? ControlSeatEntity
                ?: return@registerServerHandler

            val ship = seat.level().getLoadedShipManagingPos(seat.blockPosition()) as? LoadedServerShip
                ?: return@registerServerHandler

            val attachment = MasterAttachment.getOrCreate(ship)
            attachment.dampeners = !attachment.dampeners
        }

        RequestTriScreenPacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val level = player.level() as ServerLevel

            // TODO: Check player is in range of ship

            RequestTriScreenPacket.openScreen(packet.screen, packet.shipId, level, player)
        }

        OpenControlPanelPacket::class.registerClientHandler { packet ->
            // Packets are executed on network thread, screens must be opened on client thread
            Minecraft.getInstance().execute {
                Minecraft.getInstance().setScreen(ControlPanelScreen(packet.shipId, packet.blocks))
            }
        }

        OpenInfoScreenPacket::class.registerClientHandler { packet ->
            Minecraft.getInstance().execute {
                Minecraft.getInstance().setScreen(ShipInfoScreen(packet.shipId, packet.shipData))
            }
        }

        OpenInventoryScreenPacket::class.registerClientHandler { packet ->
            Minecraft.getInstance().execute {
                Minecraft.getInstance().setScreen(ShipInventoryScreen(packet.shipId, packet.data))
            }
        }

        UpdateBlockEntityFromControlPanelPacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer

            val level = player.level() as ServerLevel
            val pos = BlockPos.of(packet.position)

            level.server.execute {
                val posInWorld = level.toWorldCoordinates(pos.center)
                // TODO: Implement distance check + radio signal distance

                val be = level.getBlockEntity(pos)
                if (be is UpdatedFromControlPanel<*>) {
                    be.updateFromUnsafe(packet.newData)
                }
            }
        }

        UpdateShipSlugPacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer
            val level = player.level() as ServerLevel

            // TODO: Check player is in range of ship
            level.server.execute {
                val ship = level.shipObjectWorld.loadedShips.getById(packet.shipId) ?: return@execute
                val slug = StringArgumentType.escapeIfRequired(packet.newSlug)
                if (slug.isEmpty()) return@execute
                ship.slug = slug
            }
        }

        SetAnchorModePacket::class.registerServerHandler { packet, iPlayer ->
            val player = (iPlayer as MinecraftPlayer).player as ServerPlayer

            if (player.mainHandItem.item !is AnchorBlockItem) return@registerServerHandler

            player.setItemInHand(InteractionHand.MAIN_HAND, AnchorBlockItem.setMode(player.mainHandItem, packet.newMode))
        }
    }
}