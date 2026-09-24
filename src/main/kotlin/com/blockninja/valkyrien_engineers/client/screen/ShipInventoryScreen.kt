package com.blockninja.valkyrien_engineers.client.screen

import gg.essential.elementa.components.UIText
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.pixels
import org.valkyrienskies.core.api.ships.properties.ShipId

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
