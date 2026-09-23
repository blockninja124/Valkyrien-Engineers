package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.blocks.Anchor
import com.blockninja.valkyrien_engineers.blocks.Battery
import com.blockninja.valkyrien_engineers.blocks.ControlPanel
import com.blockninja.valkyrien_engineers.blocks.ControlSeat
import com.blockninja.valkyrien_engineers.blocks.Gyroscope
import com.blockninja.valkyrien_engineers.blocks.ShortThruster
import com.blockninja.valkyrien_engineers.items.AnchorBlockItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import org.valkyrienskies.core.impl.shadow.tO
import java.util.function.Supplier
import kotlin.text.get

object ModBlocks {
    val BLOCKS: DeferredRegister<Block> = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID)

    @JvmStatic
    val CONTROL_BLOCK: RegistryObject<Block> =
        registerBlockWithItem("control_seat") {
            ControlSeat()
        }

    @JvmStatic
    val THRUSTER: RegistryObject<Block> =
        registerBlockWithItem("thruster") {
            ShortThruster(Properties.of())
        }

    @JvmStatic
    val GYRO: RegistryObject<Block> =
        registerBlockWithItem("gyroscope") {
            Gyroscope()
        }

    @JvmStatic
    val BATTERY: RegistryObject<Block> =
        registerBlockWithItem("battery") {
            Battery()
        }

    @JvmStatic
    val CONTROL_PANEL: RegistryObject<Block> =
        registerBlockWithItem("control_panel") {
            ControlPanel()
        }

    @JvmStatic
    val ANCHOR: RegistryObject<Block> = registerBlockWithCustomItem("anchor", {
        Anchor()
    }, { AnchorBlockItem() })

    // For later?
    private fun <T : Block> registerBlock(name: String, block: Supplier<T>): RegistryObject<T> {
        return BLOCKS.register(name, block)
    }

    private fun <T : Block> registerBlockWithItem(name: String, block: Supplier<T>): RegistryObject<T> {
        val toReturn = BLOCKS.register(name, block)
        ModItems.ITEMS.register(name) { BlockItem(toReturn.get(), Item.Properties()) }
        return toReturn
    }

    private fun <T : Block, G : BlockItem> registerBlockWithCustomItem(name: String, block: Supplier<T>, item: Supplier<G>): RegistryObject<T> {
        val toReturn = BLOCKS.register(name, block)
        ModItems.ITEMS.register(name, item)
        return toReturn
    }

    fun register(context: FMLJavaModLoadingContext) {
        BLOCKS.register(context.modEventBus)
    }
}