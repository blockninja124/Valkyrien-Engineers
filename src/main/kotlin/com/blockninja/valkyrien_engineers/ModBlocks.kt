package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.blocks.Battery
import com.blockninja.valkyrien_engineers.blocks.ControlPanel
import com.blockninja.valkyrien_engineers.blocks.ControlSeat
import com.blockninja.valkyrien_engineers.blocks.Gyroscope
import com.blockninja.valkyrien_engineers.blocks.ShortThruster
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModBlocks {
    val BLOCKS: DeferredRegister<Block> = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID)

    @JvmStatic
    val CONTROL_BLOCK: RegistryObject<Block> =
        registerBlock("control_seat", Supplier {
            ControlSeat()
        })

    @JvmStatic
    val THRUSTER: RegistryObject<Block> =
        registerBlock("thruster", Supplier {
            ShortThruster(Properties.of())
        })

    @JvmStatic
    val GYRO: RegistryObject<Block> =
        registerBlock("gyroscope", Supplier {
            Gyroscope()
        })

    @JvmStatic
    val BATTERY: RegistryObject<Block> =
        registerBlock("battery", Supplier {
            Battery()
        })

    @JvmStatic
    val CONTROL_PANEL: RegistryObject<Block> =
        registerBlock("control_panel", Supplier {
            ControlPanel()
        })

    private fun <T : Block> registerBlock(name: String, block: Supplier<T>): RegistryObject<T> {
        val toReturn = BLOCKS.register(name, block)
        registerBlockItem(name, toReturn)
        return toReturn
    }

    private fun <T : Block> registerBlockItem(name: String, block: RegistryObject<T>): RegistryObject<Item> {
        return ModItems.ITEMS.register(name, { BlockItem(block.get(), Item.Properties()) })
    }

    fun register(context: FMLJavaModLoadingContext) {
        BLOCKS.register(context.modEventBus)
    }
}