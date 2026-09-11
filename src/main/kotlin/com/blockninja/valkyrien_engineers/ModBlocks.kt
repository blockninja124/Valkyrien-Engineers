package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.blocks.ControlBlock
import com.blockninja.valkyrien_engineers.blocks.ShortThruster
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
        BLOCKS.register("control_block", Supplier {
            ControlBlock()
        })

    @JvmStatic
    val THRUSTER: RegistryObject<Block> =
        BLOCKS.register("thruster", Supplier {
            ShortThruster(Properties.of())
        })

    fun register(context: FMLJavaModLoadingContext) {
        BLOCKS.register(context.modEventBus)
    }
}