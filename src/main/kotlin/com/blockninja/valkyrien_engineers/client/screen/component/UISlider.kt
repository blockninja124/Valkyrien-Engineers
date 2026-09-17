package com.blockninja.valkyrien_engineers.client.screen.component

import gg.essential.elementa.UIComponent
import gg.essential.elementa.components.UIBlock
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.components.UIText
import gg.essential.elementa.components.Window
import gg.essential.elementa.components.input.UITextInput
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.constraints.RelativeConstraint
import gg.essential.elementa.constraints.SiblingConstraint
import gg.essential.elementa.constraints.XConstraint
import gg.essential.elementa.dsl.basicXConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.effect
import gg.essential.elementa.dsl.minus
import gg.essential.elementa.dsl.percent
import gg.essential.elementa.dsl.pixels
import gg.essential.elementa.effects.OutlineEffect
import gg.essential.elementa.state.BasicState
import gg.essential.elementa.state.MappedState
import gg.essential.elementa.state.State
import gg.essential.universal.UKeyboard
import java.awt.Color
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

class UISlider(
    private val min: Double,
    private val max: Double,
    value: Double = min+((max-min)/2),
    private val isInteger: Boolean = false
) : UIContainer() {

    @JvmOverloads
    constructor(min: Int, max: Int, value: Int = min) : this(
        min.toDouble(),
        max.toDouble(),
        value.toDouble(),
        true
    )

    init {
        require(max > min) { "Tf you doing, the max ($max) is not bigger than the min ($min)" }
    }

    private val valueState: MappedState<Double, Double> = BasicState(clampToSliderRange(value)).map { it }

    private val decimals: Int = if(isInteger) 0 else 2

    private var beingDragged = false

    private var popup: UIComponent? = null

    var value: Double
        get() = valueState.get()
        set(newValue) {
            valueState.set(clampToSliderRange(newValue))
        }

    var intValue: Int
        get() = value.roundToInt()
        set(newValue) {
            value = newValue.toDouble()
        }

    private val track = UIBlock(Color(23, 32, 39, 255)).constrain {
        x = 0.pixels()
        y = CenterConstraint()
        width = 100.percent()
        height = 30.percent()
    } childOf this

    private val fill = UIBlock(Color(73, 110, 140, 255)).constrain {
        x = 0.pixels()
        y = 0.pixels()
        width = RelativeConstraint(0f)
        height = 100.percent()
    } childOf track

    private val grip = UIBlock(Color(103, 112, 119, 255)).constrain {
        // Keep it from going off the edges
        x = basicXConstraint { component ->
            val available = this@UISlider.getWidth() - component.getWidth()
            this@UISlider.getLeft() + available * fraction().toFloat()
        }

        y = CenterConstraint()
        width = 5.percent()
        height = 100.percent()
    } childOf this effect OutlineEffect(OUTLINE_COLOR, 1f)

    private val label = UIText("").constrain {
        x = CenterConstraint()
        y = CenterConstraint()
    } childOf this

    init {
        valueState.onSetValue { newValue ->
            label.setText(format(newValue))
            fill.setWidth(RelativeConstraint(fraction().toFloat()))
        }

        label.setText(format(this.value))
        fill.setWidth(RelativeConstraint(fraction().toFloat()))

        onMouseClick { event ->
            if (event.mouseButton != 0) return@onMouseClick

            if (UKeyboard.isCtrlKeyDown()) {
                openPopup()
                return@onMouseClick
            }

            beingDragged = true
            valueFromMouse(event.relativeX)
        }

        onMouseDrag { mouseX, _, mouseButton ->
            if (!beingDragged || mouseButton != 0) return@onMouseDrag
            valueFromMouse(mouseX)
        }

        onMouseRelease {
            beingDragged = false
        }
    }

    fun onValueChange(listener: (Double) -> Unit) = apply {
        valueState.onSetValue(listener)
    }

    fun bindValue(newValueState: State<Double>) = apply {
        valueState.rebind(newValueState)
    }

    private fun fraction(): Double = (value - min) / (max - min)

    private fun valueFromMouse(relativeX: Float) {
        val width = getWidth()
        if (width <= 0f) return

        val travel = width - grip.getWidth()
        value = if (travel <= 0f) {
            min
        } else {
            min + ((relativeX - grip.getWidth() / 2f) / travel) * (max - min)
        }

        // round to 2 decimal places when moving the slider (otherwise you get big ugly decimals)
        value = BigDecimal(value).setScale(2, RoundingMode.HALF_EVEN).toDouble()
    }

    private fun clampToSliderRange(raw: Double): Double {
        val clamped = raw.coerceIn(min, max)
        if (!isInteger) return clamped

        // Snap to nearest int
        val snapped = min + ((clamped - min)).roundToInt()
        return snapped.coerceIn(min, max)
    }

    // Cut off the decimals for int, or shorten to 2 decimals for double
    private fun format(v: Double): String =
        if (decimals == 0) v.roundToInt().toString() else BigDecimal(v).setScale(decimals, RoundingMode.HALF_EVEN).toDouble().toString()

    private fun openPopup() {
        // Don't make another popup if the user somehow manages to click the slider again
        if (popup != null) return

        val window = Window.of(this)

        val popupBackground = UIBlock(Color(0, 0, 0, 120)).constrain {
            x = 0.pixels()
            y = 0.pixels()
            width = 100.percent()
            height = 100.percent()
        }
        popupBackground.isFloating = true
        popupBackground childOf window
        popup = popupBackground

        val dialog = UIBlock(Color(43, 52, 59, 255)).constrain {
            x = CenterConstraint()
            y = CenterConstraint()

            // Hm this is hardcoded, won't scale well.
            // Can we even do relative size as a popup?
            width = 120f.pixels()
            height = 74f.pixels()
        } childOf popupBackground effect OutlineEffect(OUTLINE_COLOR, 1f)

        UIText("Enter value").constrain {
            x = CenterConstraint()
            y = 6.pixels()
        } childOf dialog

        UIText("${format(min)}..${format(max)}").constrain {
            x = CenterConstraint()
            y = SiblingConstraint(4f)
        } childOf dialog

        val inputBox = UIBlock(Color(73, 82, 89, 255)).constrain {
            x = CenterConstraint()
            y = SiblingConstraint(6f)
            width = 80.percent()
            height = 12.pixels()
        } childOf dialog

        val input = UITextInput("").constrain {
            x = 2.pixels()
            y = 2.pixels()
            width = 100.percent() - 4.pixels()
        } childOf inputBox

        val error = UIText("").constrain {
            x = CenterConstraint()
            y = SiblingConstraint(4f)
        } childOf dialog
        error.setColor(Color(220, 100, 100, 255))

        val buttons = UIContainer().constrain {
            x = CenterConstraint()
            y = SiblingConstraint(6f)
            width = 80.percent()
            height = 12.pixels()
        } childOf dialog

        val confirm = button("Confirm", buttons, 0.pixels())
        val cancel = button("Cancel", buttons, 0.pixels(alignOpposite = true))

        fun submit() {
            val parsed = input.getText().trim().toDoubleOrNull()

            when {
                parsed == null -> error.setText("Not a number")
                parsed < min || parsed > max -> error.setText("Must be in range ${format(min)}..${format(max)}")
                else -> {
                    value = parsed
                    closePopup()
                }
            }
        }

        inputBox.onMouseClick { input.grabWindowFocus() }
        input.onActivate { submit() }
        input.onUpdate { error.setText("") }
        confirm.onMouseClick { submit() }
        cancel.onMouseClick { closePopup() }

        // Leave the popup when clicking outside the popup
        popupBackground.onMouseClick { event ->
            if (event.target == popupBackground) closePopup()
        }
        popupBackground.onKeyType { _, keyCode ->
            if (keyCode == UKeyboard.KEY_ESCAPE) closePopup()
        }

        val text = if (isInteger) value.roundToInt().toString() else value.toString()
        input.setText(text)
        input.grabWindowFocus()
    }


    private fun closePopup() {
        val open = popup ?: return
        popup = null

        Window.of(this).unfocus()
        open.isFloating = false
        open.parent.removeChild(open)
    }

    // Helper for making button w/ text
    private fun button(
        text: String,
        parent: UIComponent,
        xConstraint: XConstraint,
    ): UIComponent {
        val block = UIBlock(Color(63, 72, 79, 255)).constrain {
            x = xConstraint
            y = 0.pixels()
            width = 45.percent()
            height = 100.percent()
        } childOf parent effect OutlineEffect(OUTLINE_COLOR, 1f)

        UIText(text).constrain {
            x = CenterConstraint()
            y = CenterConstraint()
        } childOf block

        return block
    }

    companion object {
        private val OUTLINE_COLOR = Color(23, 32, 39, 255)
    }
}
