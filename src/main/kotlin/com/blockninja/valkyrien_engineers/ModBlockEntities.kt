package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.blockentities.GyroscopeBlockEntity
import com.blockninja.valkyrien_engineers.blockentities.ShortThrusterBlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ModBlockEntities {
    val BLOCK_ENTITIES: DeferredRegister<BlockEntityType<*>> =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID)

    @JvmStatic
    val GYROSCOPE: RegistryObject<BlockEntityType<GyroscopeBlockEntity>> =
        BLOCK_ENTITIES.register("gyroscope") {
            BlockEntityType.Builder.of(::GyroscopeBlockEntity, ModBlocks.GYRO.get()).build(null)
        }

    @JvmStatic
    val SHORT_THRUSTER: RegistryObject<BlockEntityType<ShortThrusterBlockEntity>> =
        BLOCK_ENTITIES.register("thruster") {
            BlockEntityType.Builder.of(::ShortThrusterBlockEntity, ModBlocks.THRUSTER.get()).build(null)
        }

    fun register(context: FMLJavaModLoadingContext) {
        BLOCK_ENTITIES.register(context.modEventBus)
    }
}
