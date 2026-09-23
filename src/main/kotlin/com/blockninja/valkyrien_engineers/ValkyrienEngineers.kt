package com.blockninja.valkyrien_engineers;

import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.fml.loading.FMLEnvironment
import org.valkyrienskies.mod.api.vsApi
import com.blockninja.valkyrien_engineers.client.ModKeyBindings
import com.blockninja.valkyrien_engineers.client.ValkyrienEngineersClient
import com.blockninja.valkyrien_engineers.client.screen.ControlPanelScreen
import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.client.screen.CloseMeScreen
import com.blockninja.valkyrien_engineers.ships.MasterAttachment
import net.minecraftforge.client.event.ScreenEvent
import org.lwjgl.glfw.GLFW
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
            MinecraftForge.EVENT_BUS.addListener(::onKeyPressedPre)
            MinecraftForge.EVENT_BUS.addListener(ValkyrienEngineersClient.Companion::onScroll)
            MinecraftForge.EVENT_BUS.addListener(ValkyrienEngineersClient.Companion::onRenderLevel)
        }

        ModPackets.register()
        ModPackets.registerHandlers()

        vsApi.registerAttachment(MasterAttachment::class.java)

        ModBlocks.register(context)
        ModBlockEntities.register(context)
        ModItems.register(context)
        ModEntities.register(context)
        ModTabs.register(context)
    }

    fun onKeyPressedPre(event: ScreenEvent.KeyPressed.Pre) {
        val screen = event.screen
        if (screen !is CloseMeScreen) return
        if (event.keyCode != GLFW.GLFW_KEY_ESCAPE) return

        screen.onClose()
        event.isCanceled = true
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