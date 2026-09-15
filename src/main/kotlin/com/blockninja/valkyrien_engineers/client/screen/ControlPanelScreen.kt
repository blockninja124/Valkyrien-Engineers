package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import gg.essential.elementa.ElementaVersion
import gg.essential.elementa.WindowScreen
import gg.essential.elementa.components.ScrollComponent
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.components.UIText
import gg.essential.elementa.components.inspector.Inspector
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
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.client.event.ScreenEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.registries.ForgeRegistries
import org.lwjgl.glfw.GLFW
import java.awt.Color

class ControlPanelScreen(val gyros: List<Long>) :
    WindowScreen(ElementaVersion.V11, drawDefaultBackground = false), CloseMeScreen {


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
        x = 1.percent()
        y = 1.percent()
        width = 97.percent() - 2.percent()
        height = 100.percent() - 2.percent()
    } childOf scrollBlock

    val inspec = Inspector(window).constrain {
        x = 10.pixels(true)
        y = 10.pixels(true)
    } childOf window

    init {
        repeat(15) {
            UIBlock(Color.RED).constrain {
                y = SiblingConstraint(padding = 2f)
                width = 100.percent()
                height = 25.pixels()
            } childOf scrollContainer
        }

        UIText("This is my non-wrapping text").constrain {
            x = 2.pixels()
            y = SiblingConstraint() + 5.pixels()

            // I have no need to set a width/height, UIText sets those to the
            // inherent width/height of the passed string.
        } childOf scrollContainer

        val thing = UIBlock(Color(255, 0, 0)).constrain {
            x = 0f.pixels(true)
            y = 0f.pixels()
            width = 2.percent()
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


    override fun isPauseScreen(): Boolean {
        return false
    }

    //            graphics.renderItem(stack, 10, height / 2 - 20 + (20*i))
    private fun stackOf(id: ResourceLocation): ItemStack =
        ForgeRegistries.ITEMS.getValue(id)?.let(::ItemStack) ?: ItemStack.EMPTY
}
