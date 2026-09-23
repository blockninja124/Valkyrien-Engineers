package com.blockninja.valkyrien_engineers.items

import com.blockninja.valkyrien_engineers.ModBlocks
import com.blockninja.valkyrien_engineers.blocks.Anchor
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import org.valkyrienskies.mod.common.world.clipIncludeShips
import org.valkyrienskies.mod.common.world.vanillaClip

class AnchorBlockItem: BlockItem(ModBlocks.ANCHOR.get(), Properties()) {
    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slotId: Int, isSelected: Boolean) {
        if (!isSelected) return

        val cast = level.vanillaClip(ClipContext(entity.eyePosition, entity.eyePosition.add(entity.lookAngle.scale(10.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity))
        if (cast.type == HitResult.Type.BLOCK) {
            if (level.isClientSide) {

            }
        }
    }
}