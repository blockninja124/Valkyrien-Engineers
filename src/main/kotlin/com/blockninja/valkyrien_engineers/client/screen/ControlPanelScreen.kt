package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.client.screen.component.UIItem
import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import gg.essential.elementa.ElementaVersion
import gg.essential.elementa.WindowScreen
import gg.essential.elementa.components.ScrollComponent
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.components.UIText
import gg.essential.elementa.components.input.UITextInput
import gg.essential.elementa.components.inspector.Inspector
import gg.essential.elementa.constraints.AspectConstraint
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.constraints.SiblingConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.effect
import gg.essential.elementa.dsl.minus
import gg.essential.elementa.dsl.percent
import gg.essential.elementa.dsl.pixels
import gg.essential.elementa.dsl.plus
import gg.essential.elementa.effects.OutlineEffect
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.registries.ForgeRegistries
import java.awt.Color


class ControlPanelScreen(blocks: Map<Long, ControlBlockData>) :
    WindowScreen(ElementaVersion.V11, drawDefaultBackground = false), CloseMeScreen {

    val addedBlocks: MutableMap<UIContainer, Pair<String, BlockPos>> = mutableMapOf()

    val mainWindow = UIBlock(Color(33, 42, 49, 200)).constrain {
        x = CenterConstraint()
        y = CenterConstraint()
        width = 90f.percent()
        height = 90f.percent()
    } childOf window

    val scrollBlock = UIBlock(Color(43, 52, 59, 200)).constrain {
        x = 3f.percent()
        y = SiblingConstraint() + 5.percent()
        width = 30f.percent()
        height = 90f.percent()
    } childOf mainWindow effect OutlineEffect(Color(23, 32, 39, 255), 1f)

    val scrollContainer = ScrollComponent().constrain {
        x = 2.percent()
        y = SiblingConstraint() + 15.pixels()
        width = 95.percent() - 3.percent()
        height = 100.percent() - 15.pixels()
    } childOf scrollBlock

    val searchBox = UIBlock(Color(73, 82, 89)).constrain {
        x = 2.percent()
        y = 2.percent()

        width = 95.percent() - 3.percent()
        height = 12.pixels()
    } childOf scrollBlock

    val searchBoxTextInput = UITextInput("").constrain {
        x = 2.pixels()
        y = 2.pixels()

        width = 100.percent()
    } childOf searchBox

    val scrollbarBackground = UIBlock(Color(23, 32, 39, 100)).constrain {
        x = 0f.pixels(true)
        y = 0f.pixels()
        width = 4.percent()
        height = 100.percent()
    } childOf scrollBlock

    val scrollbarGrip = UIBlock(Color(73, 82, 89)).constrain {
        x = 0.pixels()
        y = 0.pixels()
        width = 100.percent()
        height = 10.percent()
    } childOf scrollbarBackground

    val inspec = Inspector(window).constrain {
        x = 10.pixels(true)
        y = 10.pixels(true)
    } childOf window

    init {
        blocks.forEach { (l, d) ->
            addBlock(BlockPos.of(l), stackOf(ResourceLocation.parse(d.id)), d.name)
        }

        searchBox.onMouseClick { searchBoxTextInput.grabWindowFocus() }

        searchBoxTextInput.onKeyType { c, i ->
            scrollContainer.filterChildren { component ->
                addedBlocks[component]?.first?.contains(searchBoxTextInput.getText(), true) == true
            }
        }

        scrollContainer.setScrollBarComponent(scrollbarGrip, true, false)
    }

    private fun addBlock(position: BlockPos, stack: ItemStack, name: String) {
        val container = UIContainer().constrain {
            y = SiblingConstraint(padding = 1f)
            width = 100.percent()
            height = 25.pixels()
        } childOf scrollContainer

        addedBlocks[container] = Pair(name, position)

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
