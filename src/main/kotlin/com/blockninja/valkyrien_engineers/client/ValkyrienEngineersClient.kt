package com.blockninja.valkyrien_engineers.client

import com.blockninja.valkyrien_engineers.ModBlocks
import com.blockninja.valkyrien_engineers.ModEntities
import com.blockninja.valkyrien_engineers.blocks.Anchor
import com.blockninja.valkyrien_engineers.blocks.Anchor.Companion.getPlacement
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity
import com.blockninja.valkyrien_engineers.items.AnchorBlockItem
import com.mojang.math.Axis
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.Sheets
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraftforge.client.event.EntityRenderersEvent
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.model.data.ModelData
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import org.joml.Quaterniond
import org.joml.Quaternionf
import org.valkyrienskies.mod.client.EmptyRenderer
import org.valkyrienskies.mod.common.isBlockInShipyard
import org.valkyrienskies.mod.common.toWorldCoordinates
import org.valkyrienskies.mod.common.world.clipIncludeShips
import org.valkyrienskies.mod.common.world.vanillaClip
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

        @JvmStatic
        fun onRenderLevel(event: RenderLevelStageEvent) {
            if (event.stage != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return

            val mc = Minecraft.getInstance()
            val player = mc.player ?: return
            val level = mc.level ?: return
            if (player.mainHandItem.item !is AnchorBlockItem) return

            // Use the interpolated eye position and look vector so the ghost doesn't lag when you turn
            val pt = event.partialTick

            val placement = getPlacement(level, player, AnchorBlockItem.getMode(player.mainHandItem), pt) ?: return

            val pos = level.toWorldCoordinates(placement.location)

            val cam = event.camera.position
            val pose = event.poseStack
            pose.pushPose()
            pose.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z)
            pose.mulPose(Quaternionf(placement.rotation)) // Face same way as player
            pose.scale(0.99f, 0.99f, 0.99f) // prevent z fighting
            pose.translate(-0.5, -0.5, -0.5) // center but -0.5 on the Y axis

            val state = ModBlocks.ANCHOR.get().defaultBlockState()
            val dispatcher = mc.blockRenderer
            val buffers = mc.renderBuffers().bufferSource()
            val renderType = Sheets.translucentCullBlockSheet()
            val consumer = AlphaVertexConsumer(buffers.getBuffer(renderType), 0.5f)

            dispatcher.modelRenderer.renderModel(
                pose.last(), consumer, state, dispatcher.getBlockModel(state),
                0.7f, 0.7f, 0.7f,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, null
            )
            buffers.endBatch(renderType)
            pose.popPose()
        }
    }
}