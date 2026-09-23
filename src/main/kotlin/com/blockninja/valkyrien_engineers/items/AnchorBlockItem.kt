package com.blockninja.valkyrien_engineers.items

import com.blockninja.valkyrien_engineers.ModBlocks
import com.blockninja.valkyrien_engineers.blocks.Anchor
import com.blockninja.valkyrien_engineers.blocks.Anchor.Companion.getPlacement
import com.blockninja.valkyrien_engineers.client.ModKeyBindings
import com.blockninja.valkyrien_engineers.packets.SetAnchorModePacket
import com.mojang.math.Axis
import gg.essential.elementa.components.ScrollComponent
import net.minecraft.client.Minecraft
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Rotation.NONE
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import org.joml.Quaterniond
import org.joml.Vector3d
import org.valkyrienskies.core.impl.shadow.cu
import org.valkyrienskies.core.internal.ships.VsiServerShip
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.common.isBlockInShipyard
import org.valkyrienskies.mod.common.shipObjectWorld
import org.valkyrienskies.mod.common.shipWorldNullable
import org.valkyrienskies.mod.common.util.toBlockPos
import org.valkyrienskies.mod.common.util.toJOML
import org.valkyrienskies.mod.common.vsCore
import org.valkyrienskies.mod.common.world.clipIncludeShips
import org.valkyrienskies.mod.common.world.vanillaClip
import org.valkyrienskies.mod.common.yRange
import org.valkyrienskies.mod.util.relocateBlock

class AnchorBlockItem: BlockItem(ModBlocks.ANCHOR.get(), Properties()) {

    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slotId: Int, isSelected: Boolean) {
        if (!level.isClientSide || !isSelected) return

        if (ModKeyBindings.anchor_mode.consumeClick()) {
            val currentMode = getMode(stack)
            val index = (currentMode.ordinal + 1) % Anchor.AnchorMode.entries.size
            val newMode = Anchor.AnchorMode.entries.toTypedArray()[index]
            with (vsCore.simplePacketNetworking) {
                SetAnchorModePacket(newMode).sendToServer()
            }
            Minecraft.getInstance().player?.sendSystemMessage(Component.literal("Set mode to: ${newMode.name}"))
        }
    }

    override fun place(context: BlockPlaceContext): InteractionResult {
        val level = context.level as? ServerLevel ?: return InteractionResult.SUCCESS
        val entity = context.player ?: return InteractionResult.FAIL

        if (context.hand != InteractionHand.MAIN_HAND) return super.place(context)
        val placement = getPlacement(level, entity, getMode(context.itemInHand)) ?: return super.place(context)

        if (level.isBlockInShipyard(placement.blockPos)) return super.place(
            BlockPlaceContext(
                level,
                entity,
                context.hand,
                context.itemInHand,
                BlockHitResult(
                    placement.blockPos.center,
                    Direction.DOWN,
                    placement.blockPos,
                    true
                )
            )
        )

        val serverShip =
            level.shipObjectWorld.createNewShipAtBlock(placement.blockPos.toJOML(), false, 1.0, level.dimensionId)

        val centerPos = serverShip.chunkClaim.getCenterBlockCoordinates(level.yRange).toBlockPos()

        val newTransform = vsCore.newBodyTransform(
            placement.location.toJOML(),
            placement.rotation,
            Vector3d(0.999, 0.999, 0.999),
            centerPos.center.toJOML(),
            )
        serverShip.isStatic = true
        (serverShip as VsiServerShip).unsafeSetTransform(newTransform)

        return super.place(
            BlockPlaceContext(
                level,
                entity,
                context.hand,
                context.itemInHand,
                BlockHitResult(
                    centerPos.center,
                    Direction.DOWN,
                    centerPos,
                    true
                )
            )
        )
    }

    companion object {
        // Note: NBT is only synced server -> client so we use a custom packet
        // When client changes the mode
        fun getMode(stack: ItemStack): Anchor.AnchorMode {
            val name = stack.tag?.getString("anchor_mode") ?: return Anchor.AnchorMode.FREE
            return Anchor.AnchorMode.entries.firstOrNull { it.name == name } ?: Anchor.AnchorMode.FREE
        }

        fun setMode(stack: ItemStack, mode: Anchor.AnchorMode): ItemStack {
            stack.orCreateTag.putString("anchor_mode", mode.name)
            return stack
        }
    }
}