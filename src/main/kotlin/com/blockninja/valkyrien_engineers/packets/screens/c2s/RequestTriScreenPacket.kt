package com.blockninja.valkyrien_engineers.packets.screens.c2s

import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenControlPanelPacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenInfoScreenPacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenInventoryScreenPacket
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.player.Player
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.LoadedServerShip
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.networking.simple.SimplePacket
import org.valkyrienskies.mod.common.playerWrapper
import org.valkyrienskies.mod.common.shipObjectWorld
import org.valkyrienskies.mod.common.vsCore
import kotlin.math.roundToInt

// Client -> Server
data class RequestTriScreenPacket(
    val screen: TriScreenType,
    val shipId: ShipId
) : SimplePacket {
    enum class TriScreenType {
        INVENTORY,
        CONTROL,
        INFO
    }

    companion object {
        /**
         * Should be called from server side!
         */
        fun openScreen(screen: TriScreenType, shipId: ShipId, level: ServerLevel, player: Player) {
            val ship = level.shipObjectWorld.loadedShips.getById(shipId) ?: return
            openScreen(screen, ship, player)
        }

        /**
         * Should be called from server side!
         */
        fun openScreen(screen: TriScreenType, ship: LoadedServerShip, player: Player) {
            val attachment = MasterAttachment.getOrCreate(ship)

            if (screen == TriScreenType.CONTROL) {
                with (vsCore.simplePacketNetworking) {
                    OpenControlPanelPacket(ship.id, attachment.getControlBlocks()).sendToClient(player.playerWrapper)
                }
            }

            if (screen == TriScreenType.INFO) {
                with (vsCore.simplePacketNetworking) {
                    OpenInfoScreenPacket(
                        ship.id,
                        OpenInfoScreenPacket.ShipInfoData(
                            ship.slug ?: "",
                            ship.shipAABB?.extent(Vector3d())?.length()?.roundToInt() ?: 0,
                            ship.inertiaData.mass,
                            attachment.station.isStation
                        )
                    ).sendToClient(player.playerWrapper)
                }
            }

            if (screen == TriScreenType.INVENTORY) {
                with (vsCore.simplePacketNetworking) {
                    OpenInventoryScreenPacket(ship.id, false).sendToClient(player.playerWrapper)
                }
            }
        }
    }
}