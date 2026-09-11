package com.blockninja.valkyrien_engineers;

import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.fml.loading.FMLEnvironment
import org.valkyrienskies.mod.api.vsApi
import com.blockninja.valkyrien_engineers.client.ModKeyBindings
import com.blockninja.valkyrien_engineers.client.ValkyrienEngineersClient
import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.ModPackets
import com.blockninja.valkyrien_engineers.ships.GyroControl
import com.blockninja.valkyrien_engineers.ships.ShipControl
import org.valkyrienskies.core.api.VsBeta


@OptIn(VsBeta::class)
@Mod(MOD_ID)
class ValkyrienEngineers {

    init {
        val modEventBus = FMLJavaModLoadingContext.get().modEventBus
        val context = FMLJavaModLoadingContext.get()

        modEventBus.addListener(::init)
        if (FMLEnvironment.dist.isClient) {
            modEventBus.addListener(ValkyrienEngineersClient.Companion::clientInit)
            modEventBus.addListener(ValkyrienEngineersClient.Companion::registerEntityRenderers)
            modEventBus.addListener(ModKeyBindings::register)
        }

        ModPackets.register()
        ModPackets.registerHandlers()

        vsApi.registerAttachment(ShipControl::class.java)
        vsApi.registerAttachment(GyroControl::class.java)

        ModBlocks.register(context)
        ModItems.register(context)
        ModEntities.register(context)
    }

    companion object {
        const val MOD_ID = "valkyrien_engineers"

        @JvmStatic
        fun init(event: FMLCommonSetupEvent) {
            // Put anything initialized on forge-side here.
            vsApi.physTickEvent.on {

            }
        }
    }
}