package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.packets.screens.RequestTriScreenPacket
import gg.essential.elementa.ElementaVersion
import gg.essential.elementa.WindowScreen
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.components.inspector.Inspector
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.constraints.ChildBasedSizeConstraint
import gg.essential.elementa.constraints.SiblingConstraint
import gg.essential.elementa.dsl.boundTo
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.percent
import gg.essential.elementa.dsl.pixels
import net.minecraftforge.fml.loading.FMLEnvironment
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.common.vsCore
import java.awt.Color

/**
 * The base class used for the 3 main screens:
 * - Inventory
 * - Control Panel
 * - Ship info
 * The shared class allows them to abstract away the basic window setup + top buttons
 */
open class TriScreen(val shipId: ShipId) :
    WindowScreen(ElementaVersion.V11, drawDefaultBackground = false), CloseMeScreen {

    val topBar = UIContainer().constrain {
        x = CenterConstraint()
        y = 1.percent()
        width = 90f.percent()
        height = 5.percent()
    }  childOf window

    val mainWindow = UIBlock(Color(33, 42, 49, 200)).constrain {
        x = CenterConstraint()
        y = SiblingConstraint()
        width = 90f.percent()
        height = 84f.percent()
    } childOf window

    //region Top buttons
    val buttonRow = UIContainer().constrain {
        x = CenterConstraint()
        y = CenterConstraint()
        width = ChildBasedSizeConstraint(2f)
        height = 100.percent()
    } childOf topBar

    val inventoryButton = UIBlock(Color(255, 0, 0)).constrain {
        x = 2.percent()
        y = CenterConstraint()
        width = 25.percent() boundTo topBar
        height = 100.percent()
    } childOf buttonRow

    val controlButton = UIBlock(Color(255, 0, 0)).constrain {
        x = SiblingConstraint(2f)
        y = CenterConstraint()
        width = 25.percent() boundTo topBar
        height = 100.percent()
    } childOf buttonRow

    val infoButton = UIBlock(Color(255, 0, 0)).constrain {
        x = SiblingConstraint(2f)
        y = CenterConstraint()
        width = 25.percent() boundTo topBar
        height = 100.percent()
    } childOf buttonRow
    //endregion

    init {
        if (!FMLEnvironment.production) {
            val inspec = Inspector(window).constrain {
                x = 10.pixels(true)
                y = 10.pixels(true)
            } childOf window
        }

        if (this is ControlPanelScreen) {
            controlButton.setColor(Color(255, 255, 0))
        }

        if (this is ShipInfoScreen) {
            infoButton.setColor(Color(255, 255, 0))
        }

        if (this is ShipInventoryScreen) {
            inventoryButton.setColor(Color(255, 255, 0))
        }

        controlButton.onMouseClick {
            if (this@TriScreen is ControlPanelScreen) return@onMouseClick
            with (vsCore.simplePacketNetworking) {
                RequestTriScreenPacket(RequestTriScreenPacket.TriScreenType.CONTROL, shipId).sendToServer()
            }
        }

        infoButton.onMouseClick {
            if (this@TriScreen is ShipInfoScreen) return@onMouseClick
            with (vsCore.simplePacketNetworking) {
                RequestTriScreenPacket(RequestTriScreenPacket.TriScreenType.INFO, shipId).sendToServer()
            }
        }

        inventoryButton.onMouseClick {
            if (this@TriScreen is ShipInventoryScreen) return@onMouseClick
            with (vsCore.simplePacketNetworking) {
                RequestTriScreenPacket(RequestTriScreenPacket.TriScreenType.INVENTORY, shipId).sendToServer()
            }
        }
    }
}