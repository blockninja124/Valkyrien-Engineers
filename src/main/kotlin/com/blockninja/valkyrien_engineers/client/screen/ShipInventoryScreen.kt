package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.ships.modules.VisibleInControlPanel
import com.blockninja.valkyrien_engineers.client.screen.component.UIItem
import com.blockninja.valkyrien_engineers.client.screen.component.UISlider
import com.blockninja.valkyrien_engineers.packets.screens.OpenInfoScreenPacket
import com.blockninja.valkyrien_engineers.packets.screens.UpdateBlockEntityFromControlPanelPacket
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
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.impl.game.ships.ShipData
import org.valkyrienskies.mod.common.vsCore
import java.awt.Color
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.reflect.KMutableProperty1

class ShipInventoryScreen(shipId: ShipId, val data: Boolean) : TriScreen(shipId) {

    val underConstruction = UIText("Under construction").constrain {
        x = CenterConstraint()
        y = CenterConstraint()
        height = 25.pixels()
    } childOf window

    init {
        //shipData.attachmentHolder.getAttachment()
    }

    override fun isPauseScreen(): Boolean {
        return false
    }
}
