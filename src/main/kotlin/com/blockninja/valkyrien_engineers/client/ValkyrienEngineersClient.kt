package com.blockninja.valkyrien_engineers.client

import com.blockninja.valkyrien_engineers.ModEntities
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraftforge.client.event.EntityRenderersEvent
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import org.valkyrienskies.mod.client.EmptyRenderer
import kotlin.math.min
import kotlin.math.pow

class ValkyrienEngineersClient {
    companion object {

        @JvmStatic
        fun clientInit(event: FMLClientSetupEvent) {
            // Put anything initialized on forge-side client here.
        }

        @JvmStatic
        fun registerEntityRenderers(event: EntityRenderersEvent.RegisterRenderers) {
            event.registerEntityRenderer(ModEntities.CONTROL_SEAT.get(), ::EmptyRenderer)
        }

        // TODO: Make the 6 steps + 5 max render distance scale configurable
        @JvmStatic
        fun onScroll(event: InputEvent.MouseScrollingEvent) {
            val mc = Minecraft.getInstance()

            val vehicle = mc.player?.vehicle
            if (vehicle !is ControlSeatEntity) return

            if (!ModKeyBindings.freecam.isDown) return

            // Don't go past render distance (ugly fog)
            // Also cap out at 6 render distance so we don't zoom out crazy far
            val targetDistance = (min(Minecraft.getInstance().options.renderDistance().get(), 5) * 16.0) - 10.0

            // 6 scroll steps to go from min to max
            // Moves slower at close-quarters, faster as you get really zoomed out
            val steps = 6.0
            val factor = (targetDistance / 4.0).pow(1.0 / steps)
            ZoomStorage.distance = (ZoomStorage.distance * factor.pow(-event.scrollDelta))
                .coerceIn(4.0, targetDistance)

            // Auto-toggle between first and third person
            if (ZoomStorage.distance == 0.0 && (mc.options.cameraType != CameraType.FIRST_PERSON)) {
                mc.options.cameraType = CameraType.FIRST_PERSON
            }
            if (ZoomStorage.distance > 0.0 && (mc.options.cameraType == CameraType.FIRST_PERSON)) {
                mc.options.cameraType = CameraType.THIRD_PERSON_BACK
            }

            // Stop hotbar
            event.isCanceled = true
        }
    }
}