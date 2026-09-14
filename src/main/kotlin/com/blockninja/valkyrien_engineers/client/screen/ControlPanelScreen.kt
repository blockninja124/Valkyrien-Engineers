package com.blockninja.valkyrien_engineers.client.screen

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.registries.ForgeRegistries

class ControlPanelScreen(val gyros: List<Long>) :
    Screen(Component.translatable("screen.valkyrien_engineers.control_panel")) {

    override fun init() {
        addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE) { onClose() }
                .bounds(width / 2 - BUTTON_WIDTH / 2, height / 2 + 20, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build()
        )
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        //renderBackground(graphics)
        graphics.fillGradient(0+50, 0+50, this.width-50, this.height-50, 0xEE212A31.toInt(), 0xEE212A31.toInt())

        graphics.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFF)
        var i = 0
        for (pos in gyros) {
            val pos = BlockPos.of(pos)
            val stack = stackOf(ResourceLocation.fromNamespaceAndPath(MOD_ID, "gyroscope"))
            graphics.renderItem(stack, 10, height / 2 - 20 + (20*i))

            graphics.drawCenteredString(
                font,
                Component.literal("${pos.x}, ${pos.y}, ${pos.z}"),
                width / 2,
                height / 2 - 20 + (20*i),
                0xA0A0A0
            )
            i += 1
        }

        super.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun isPauseScreen(): Boolean = false

    private fun stackOf(id: ResourceLocation): ItemStack =
        ForgeRegistries.ITEMS.getValue(id)?.let(::ItemStack) ?: ItemStack.EMPTY

    companion object {
        private const val BUTTON_WIDTH = 100
        private const val BUTTON_HEIGHT = 20
    }
}
