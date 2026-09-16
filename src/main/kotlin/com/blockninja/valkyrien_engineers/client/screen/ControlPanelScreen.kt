package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.ModBlocks
import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.client.screen.component.UIItem
import gg.essential.elementa.ElementaVersion
import gg.essential.elementa.WindowScreen
import gg.essential.elementa.components.ScrollComponent
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.components.UIText
import gg.essential.elementa.components.inspector.Inspector
import gg.essential.elementa.constraints.AspectConstraint
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.constraints.ChildBasedMaxSizeConstraint
import gg.essential.elementa.constraints.ChildBasedSizeConstraint
import gg.essential.elementa.constraints.SiblingConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.effect
import gg.essential.elementa.dsl.minus
import gg.essential.elementa.dsl.percent
import gg.essential.elementa.dsl.pixels
import gg.essential.elementa.dsl.plus
import gg.essential.elementa.effects.OutlineEffect
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.commands.arguments.coordinates.BlockPosArgument
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraftforge.client.event.ScreenEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.registries.ForgeRegistries
import org.lwjgl.glfw.GLFW
import java.awt.Color

data class ControlBlockData(val id: String, val name: String)

class ControlPanelScreen(blocks: Map<Long, ControlBlockData>) :
    WindowScreen(ElementaVersion.V11, drawDefaultBackground = false), CloseMeScreen {

    val addedBlocks: MutableMap<UIContainer, BlockPos> = mutableMapOf()

    val mainWindow = UIBlock(Color(33, 42, 49, 200)).constrain {
        x = CenterConstraint()
        y = CenterConstraint()
        width = 90f.percent()
        height = 90f.percent()
    } childOf window

    val scrollBlock = UIContainer().constrain {
        x = 3f.percent()
        y = SiblingConstraint() + 5.percent()
        width = 30f.percent()
        height = 90f.percent()
    } childOf mainWindow effect OutlineEffect(Color.BLUE, 2f)

    val scrollContainer = ScrollComponent().constrain {
        x = 2.percent()
        y = 2.percent()
        width = 95.percent() - 3.percent()
        height = 100.percent() - 3.percent()
    } childOf scrollBlock

    val inspec = Inspector(window).constrain {
        x = 10.pixels(true)
        y = 10.pixels(true)
    } childOf window

    init {
        blocks.forEach { (l, d) ->
            addBlock(BlockPos.of(l), stackOf(ResourceLocation.parse(d.id)), d.name)
        }

        val thing = UIBlock(Color(255, 0, 0)).constrain {
            x = 0f.pixels(true)
            y = 0f.pixels()
            width = 4.percent()
            height = 100.percent()
        } childOf scrollBlock

        val grip = UIBlock(Color(255, 255, 0)).constrain {
            x = 0.pixels()
            y = 0.pixels()
            width = 100.percent()
            height = 10.percent()
        } childOf thing

        scrollContainer.setScrollBarComponent(grip, true, false)
    }

    private fun addBlock(position: BlockPos, stack: ItemStack, name: String) {
        val container = UIContainer().constrain {
            y = SiblingConstraint(padding = 2f)
            width = 100.percent()
            height = 25.pixels()
        } childOf scrollContainer

        addedBlocks[container] = position

        UIItem(stack).constrain {
            x = 0.pixels()
            y = CenterConstraint()
            height = 70.percent()
            width = AspectConstraint()
        } childOf container

        UIText(name).constrain {
            x = SiblingConstraint() + 2.percent()
            y = CenterConstraint()
        } childOf container
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    //            graphics.renderItem(stack, 10, height / 2 - 20 + (20*i))
    private fun stackOf(id: ResourceLocation): ItemStack =
        ForgeRegistries.ITEMS.getValue(id)?.let(::ItemStack) ?: ItemStack.EMPTY
}
