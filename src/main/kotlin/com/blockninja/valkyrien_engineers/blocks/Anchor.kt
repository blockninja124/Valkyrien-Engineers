package com.blockninja.valkyrien_engineers.blocks

import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import com.mojang.math.Axis
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.api.toJOMLd
import org.valkyrienskies.mod.api.toMinecraft
import org.valkyrienskies.mod.common.getLoadedShipManagingPos
import org.valkyrienskies.mod.common.getShipsIntersecting
import org.valkyrienskies.mod.common.isBlockInShipyard
import org.valkyrienskies.mod.common.util.toDoubles
import org.valkyrienskies.mod.common.world.clipIncludeShips

class Anchor: Block(Properties.of()) {

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, movedByPiston: Boolean) {
        level.scheduleTick(pos, state.block, 2)
    }

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (level !is ServerLevel) return
        val ship = level.getLoadedShipManagingPos(pos) ?: return
        MasterAttachment.getOrCreate(ship).station.isStation = true
    }

    enum class AnchorMode {
        FREE,
        GLOBAL,
        PROXIMITY
    }

    data class PlacementResult(val blockPos: BlockPos, val location: Vec3, val rotation: Quaterniond)

    companion object {
        fun getPlacement(level: Level, player: Player, mode: AnchorMode, pt: Float = 1.0f): PlacementResult? {
            var mode = mode
            val cast = level.clipIncludeShips(
                ClipContext(
                    player.getEyePosition(pt),
                    player.getEyePosition(pt).add(player.getViewVector(pt).scale(player.blockReach)),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player
                )
            )
            if (level.isBlockInShipyard(cast.blockPos)) return null
            if (cast.type != HitResult.Type.BLOCK) return null

            if (mode == AnchorMode.PROXIMITY) {
                val ships = level.getShipsIntersecting(AABB(cast.blockPos).inflate(5.0))
                val ship = ships.minByOrNull { it.transform.positionInWorld.distance(cast.location.toJOML()) }
                if (ship != null) {
                    val biasedLocation = cast.location.toJOML().add(cast.direction.normal.toJOMLd().mul(0.1))
                    val shipyardPos = BlockPos.containing(ship.worldToShip.transformPosition(biasedLocation).toMinecraft())
                    val shipyardLocation = shipyardPos.center
                    val rotation = ship.transform.shipToWorldRotation
                    return PlacementResult(shipyardPos, shipyardLocation, Quaterniond(rotation))
                }
                // Defer to FREE mode if there's no ships nearby
                mode = AnchorMode.FREE
            }

            if (mode == AnchorMode.FREE) {
                val pos = cast.blockPos.offset(cast.direction.normal)
                var location = cast.location
                if (player.isShiftKeyDown) {
                    location = location.add(cast.direction.normal.toDoubles().scale(0.5))
                }
                val rotation = Quaterniond(Axis.YP.rotationDegrees(-player.yRot)).normalize()
                return PlacementResult(pos, location, rotation)
            }

            if (mode == AnchorMode.GLOBAL) {
                val pos = cast.blockPos.offset(cast.direction.normal)
                var location = pos.center
                if (!player.isShiftKeyDown) {
                    location = location.subtract(cast.direction.normal.toDoubles().scale(0.5))
                }
                val rotation = Quaterniond()
                return PlacementResult(pos, location, rotation)
            }

            return null
        }
    }
}