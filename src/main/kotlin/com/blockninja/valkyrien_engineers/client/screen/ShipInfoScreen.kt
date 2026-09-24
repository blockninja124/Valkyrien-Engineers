package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.packets.screens.c2s.UpdateShipSlugPacket
import com.blockninja.valkyrien_engineers.packets.screens.s2c.OpenInfoScreenPacket
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIText
import gg.essential.elementa.components.input.UITextInput
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.constraints.SiblingConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.percent
import gg.essential.elementa.dsl.pixels
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.common.vsCore
import java.awt.Color

class ShipInfoScreen(shipId: ShipId, val shipData: OpenInfoScreenPacket.ShipInfoData) : TriScreen(shipId) {

    init {
        val text = UIText("Ship name").constrain {
            x = CenterConstraint()
            y = CenterConstraint()

            height = 12.pixels()
        } childOf mainWindow

        val box = UIBlock(Color(73, 82, 89)).constrain {
            x = CenterConstraint()
            y = SiblingConstraint()

            width = 30.percent()
            height = 12.pixels()
        } childOf mainWindow

        val textInput = UITextInput("").constrain {
            x = 0.pixels()
            y = 0.pixels()

            height = 100.percent()
            width = 100.percent()
        } childOf box

        box.onMouseClick { textInput.grabWindowFocus() }

        textInput.setText(shipData.slug)

        textInput.onKeyType { c, i ->
            with(vsCore.simplePacketNetworking) {
                UpdateShipSlugPacket(shipId, textInput.getText()).sendToServer()
            }
        }
    }

    override fun isPauseScreen(): Boolean {
        return false
    }
}
