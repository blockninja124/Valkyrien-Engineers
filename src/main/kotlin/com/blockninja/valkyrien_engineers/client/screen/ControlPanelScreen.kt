package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.ships.modules.VisibleInControlPanel
import com.blockninja.valkyrien_engineers.client.screen.component.UIItem
import com.blockninja.valkyrien_engineers.client.screen.component.UISlider
import com.blockninja.valkyrien_engineers.packets.UpdateBlockEntityFromControlPanelPacket
import com.blockninja.valkyrien_engineers.ships.modules.ControlBlockData
import gg.essential.elementa.ElementaVersion
import gg.essential.elementa.UIComponent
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
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.registries.ForgeRegistries
import org.valkyrienskies.mod.common.vsCore
import java.awt.Color
import kotlin.collections.component1
import kotlin.collections.component2

class ControlPanelScreen(var blocks: Map<Long, ControlBlockData>) :
    WindowScreen(ElementaVersion.V11, drawDefaultBackground = false), CloseMeScreen {

    val addedBlocks: MutableMap<UIBlock, ControlBlockData> = mutableMapOf()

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

    val middleBlock = UIBlock(Color(43, 52, 59, 200)).constrain {
        x = SiblingConstraint() + 3f.percent()
        y = 5.percent()
        width = 40f.percent()
        height = 90f.percent()
    } childOf mainWindow effect OutlineEffect(Color(23, 32, 39, 255), 1f)

    val middleBlockScroll = ScrollComponent().constrain {
        x = 2.percent()
        y = SiblingConstraint() + 5.pixels()
        width = 95.percent() - 3.percent()
        height = 98.percent() - 5.pixels()
    } childOf middleBlock

    val middleScrollbarBackground = UIBlock(Color(23, 32, 39, 100)).constrain {
        x = 0f.pixels(true)
        y = 0f.pixels()
        width = 4.percent()
        height = 100.percent()
    } childOf middleBlock

    val middleScrollbarGrip = UIBlock(Color(73, 82, 89)).constrain {
        x = 0.pixels()
        y = 0.pixels()
        width = 100.percent()
        height = 10.percent()
    } childOf middleScrollbarBackground

    val inspec = Inspector(window).constrain {
        x = 10.pixels(true)
        y = 10.pixels(true)
    } childOf window

    /**
     * Which block in the scroll container is the user selecting.
     *
     * Used for the lighter-background decoration
     */
    var activeBlock: UIBlock? = null

    init {

        setupBlocks()

        searchBox.onMouseClick { searchBoxTextInput.grabWindowFocus() }

        searchBoxTextInput.onKeyType { c, i ->
            scrollContainer.filterChildren { component ->
                addedBlocks[component]?.name?.contains(searchBoxTextInput.getText(), true) == true
            }
        }

        scrollContainer.setScrollBarComponent(scrollbarGrip, true, false)
        middleBlockScroll.setScrollBarComponent(middleScrollbarGrip, true, false)
    }

    private fun setupBlocks() {
        scrollContainer.clearChildren()

        blocks.forEach { (l, d) ->
            addBlock(l, stackOf(ResourceLocation.parse(d.id)), d)
        }
    }

    private fun addBlock(position: Long, stack: ItemStack, data: ControlBlockData) {
        val container = UIBlock(Color(0, 0, 0, 0)).constrain {
            y = SiblingConstraint(padding = 1f)
            width = 100.percent()
            height = 25.pixels()
        } childOf scrollContainer

        // Sussy reflection, yay
        container.onMouseClick { event ->
            val data = addedBlocks[container] ?: return@onMouseClick

            activeBlock?.setColor(Color(0, 0, 0, 0))
            container.setColor(Color(255, 255, 255, 50))
            activeBlock = container

            val properties = data::class.members
                .filterIsInstance<kotlin.reflect.KMutableProperty1<*, *>>()
                .filter { it.annotations.any { annotation -> annotation is VisibleInControlPanel } }

            middleBlockScroll.clearChildren()
            for (property in properties) {
                //println("${property.name} = ${property.getter.call(data)}")
                val annotation = property.annotations
                    .filterIsInstance<VisibleInControlPanel>()
                    .firstOrNull()
                addOption(property.name, property.getter.call(data), annotation!!) { value ->
                    property.setter.call(data, value)
                    // TODO: Bad bad recreating whole thing
                    setupBlocks()

                    with (vsCore.simplePacketNetworking) {
                        UpdateBlockEntityFromControlPanelPacket(position, data).sendToServer()
                    }
                }
            }
        }

        addedBlocks[container] = data

        UIItem(stack).constrain {
            x = 0.pixels()
            y = CenterConstraint()
            height = 70.percent()
            width = AspectConstraint()
        } childOf container

        UIText(data.name).constrain {
            x = SiblingConstraint() + 2.percent()
            y = CenterConstraint()
        } childOf container
    }

    private fun addOption(name: String, value: Any?, annotation: VisibleInControlPanel, setter: (Any) -> Unit) {
        value ?: return

        UIText(name).constrain {
            x = CenterConstraint()
            y = SiblingConstraint(15f)

            height = 12.pixels()
        } childOf middleBlockScroll

        if (value is String) {
            val box = UIBlock(Color(73, 82, 89)).constrain {
                x = CenterConstraint()
                y = SiblingConstraint()

                width = 80.percent()
                height = 12.pixels()
            } childOf middleBlockScroll

            val textInput = UITextInput("").constrain {
                x = 0.pixels()
                y = 0.pixels()

                height = 100.percent()
                width = 100.percent()
            } childOf box

            box.onMouseClick { textInput.grabWindowFocus() }

            textInput.setText(value)

            textInput.onKeyType { c, i ->
                setter(textInput.getText())
            }
        }

        if (value is Int) {
            val slider = UISlider(annotation.min.toInt(), annotation.max.toInt(), value).constrain {
                x = CenterConstraint()
                y = SiblingConstraint()

                width = 80.percent()
                height = 12.pixels()
            } childOf middleBlockScroll

            slider.onValueChange { d ->
                setter(d.toInt())
            }
        }

        if (value is Double) {
            val slider = UISlider(annotation.min, annotation.max, value).constrain {
                x = CenterConstraint()
                y = SiblingConstraint()

                width = 80.percent()
                height = 12.pixels()
            } childOf middleBlockScroll

            slider.onValueChange { d ->
                setter(d)
            }
        }
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    private fun stackOf(id: ResourceLocation): ItemStack =
        ForgeRegistries.ITEMS.getValue(id)?.let(::ItemStack) ?: ItemStack.EMPTY
}
