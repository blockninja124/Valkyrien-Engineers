package com.blockninja.valkyrien_engineers.client

import com.blockninja.valkyrien_engineers.ModEntities
import com.blockninja.valkyrien_engineers.entity.ControlSeatEntity
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraftforge.client.event.EntityRenderersEvent
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.mod.client.EmptyRenderer
import org.valkyrienskies.mod.common.getShipManagingPos
import kotlin.math.max
import kotlin.math.min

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

        @JvmStatic
        fun onScroll(event: InputEvent.MouseScrollingEvent) {
            val mc = Minecraft.getInstance()

            val vehicle = mc.player?.vehicle
            if (vehicle !is ControlSeatEntity) return

            if (!ModKeyBindings.freecam.isDown) return

            val ship = mc.level.getShipManagingPos(vehicle.position()) ?: return

            val shipDistance = max(getShipSize(ship), 4.0)
            // Don't go past render distance (ugly fog)
            val targetDistance = min(shipDistance, (Minecraft.getInstance().options.renderDistance().get() * 16) - 10.toDouble())

            ZoomStorage.distance = (ZoomStorage.distance - event.scrollDelta).coerceIn(0.0, targetDistance)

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

        private fun getShipSize(ship: Ship): Double {
            val aabb = ship.shipAABB ?: return 1.0

            // Get the biggest axis of the AABB
            val halfExtent = aabb.extent(Vector3d())
            val size = 2.0 * max(
                halfExtent.x,
                max(halfExtent.y, halfExtent.z)
            )

            return size
        }
    }
}