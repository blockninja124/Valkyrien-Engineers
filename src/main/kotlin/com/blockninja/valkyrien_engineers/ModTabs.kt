package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModTabs {
    val TABS: DeferredRegister<CreativeModeTab> =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID)

    @JvmStatic
    val MAIN: RegistryObject<CreativeModeTab> =
        TABS.register("main", Supplier {
            CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.$MOD_ID.main"))
                .icon { ItemStack(ModBlocks.CONTROL_BLOCK.get()) }
                .displayItems { _, output ->
                    ModItems.ITEMS.entries.forEach { output.accept(it.get()) }
                }
                .build()
        })

    fun register(context: FMLJavaModLoadingContext) {
        TABS.register(context.modEventBus)
    }
}
