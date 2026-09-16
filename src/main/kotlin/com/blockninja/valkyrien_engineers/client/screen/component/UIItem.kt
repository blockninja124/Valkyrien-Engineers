package com.blockninja.valkyrien_engineers.client.screen.component

import gg.essential.elementa.UIComponent
import gg.essential.elementa.state.BasicState
import gg.essential.elementa.state.MappedState
import gg.essential.elementa.state.State
import gg.essential.elementa.state.map
import gg.essential.universal.UMatrixStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.ItemStack
import kotlin.math.min

/**
 * Renders an [ItemStack] using the vanilla item renderer, so block items keep their
 * 3d gui models.
 *
 * The item is drawn centered inside this component's bounds and scaled uniformly to fit
 * the smaller of its width/height, so a non-square component letterboxes the item rather
 * than stretching it.
 */
class UIItem constructor(
    item: State<ItemStack>
) : UIComponent() {

    @JvmOverloads
    constructor(item: ItemStack = ItemStack.EMPTY) : this(BasicState(item))

    // extra map so we can easily rebind it
    private val itemState: MappedState<ItemStack, ItemStack> = item.map { it }

    var item: ItemStack
        get() = itemState.get()
        set(value) {
            itemState.set(value)
        }

    fun bindItem(newItemState: State<ItemStack>) = apply {
        itemState.rebind(newItemState)
    }

    override fun draw(matrixStack: UMatrixStack) {
        beforeDrawCompat(matrixStack)

        val stack = itemState.get()
        if (!stack.isEmpty) {
            // Vanilla draws the item into a fixed 16x16 box, so uniformly scale that box
            // up to whichever of our dimensions is smaller.
            val size = min(getWidth(), getHeight())
            if (size > 0f) {
                val centerX = getLeft() + getWidth() / 2f
                val centerY = getTop() + getHeight() / 2f

                matrixStack.push()
                matrixStack.translate(centerX, centerY, 0f)
                matrixStack.scale(size / ITEM_SIZE, size / ITEM_SIZE, 1f)

                drawItem(matrixStack, stack)

                matrixStack.pop()
            }
        }

        @Suppress("DEPRECATION")
        super.draw(matrixStack)
    }

    private fun drawItem(matrixStack: UMatrixStack, stack: ItemStack) {
        val mc = Minecraft.getInstance()
        val bufferSource = mc.renderBuffers().bufferSource()

        // GuiGraphics starts from an identity pose, so seed it with everything Elementa has
        // accumulated (scroll offsets, parent transforms, the gui scale, ...).
        val graphics = GuiGraphics(mc, bufferSource)
        graphics.pose().mulPoseMatrix(matrixStack.peek().model)

        // renderItem centers the model on (x + 8, y + 8); we already translated to the
        // center we want, so offset back by half the item box.
        graphics.renderFakeItem(stack, -HALF_ITEM_SIZE, -HALF_ITEM_SIZE)
        graphics.flush()
    }

    companion object {
        private const val ITEM_SIZE = 16f
        private const val HALF_ITEM_SIZE = 8
    }
}
