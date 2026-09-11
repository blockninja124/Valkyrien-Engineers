package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModItems {
    val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID)

    @JvmStatic
    val CONTROL_BLOCK_ITEM: RegistryObject<Item> =
        ITEMS.register("control_block", Supplier {
            BlockItem(ModBlocks.CONTROL_BLOCK.get(), Item.Properties())
        })

    @JvmStatic
    val THRUSTER_BLOCK_ITEM: RegistryObject<Item> =
        ITEMS.register("thruster_block", Supplier {
            BlockItem(ModBlocks.THRUSTER.get(), Item.Properties())
        })

    @JvmStatic
    val GYRO_BLOCK_ITEM: RegistryObject<Item> =
        ITEMS.register("gyro_block", Supplier {
            BlockItem(ModBlocks.GYRO.get(), Item.Properties())
        })

    fun register(context: FMLJavaModLoadingContext) {
        ITEMS.register(context.modEventBus)
    }
}
