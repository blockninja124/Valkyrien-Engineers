package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import net.minecraft.world.item.Item
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries

object ModItems {
    val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID)

    fun register(context: FMLJavaModLoadingContext) {
        ITEMS.register(context.modEventBus)
    }
}
