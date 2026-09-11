package com.blockninja.valkyrien_engineers.client

import com.blockninja.valkyrien_engineers.ModEntities
import net.minecraftforge.client.event.EntityRenderersEvent
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import org.valkyrienskies.mod.client.EmptyRenderer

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
    }
}