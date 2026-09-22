package com.blockninja.valkyrien_engineers

import com.blockninja.valkyrien_engineers.ValkyrienEngineers.Companion.MOD_ID
import com.blockninja.valkyrien_engineers.entities.ControlSeatEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import org.valkyrienskies.mod.common.ValkyrienSkiesMod

object ModEntities {
    val ENTITIES: DeferredRegister<EntityType<*>> = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID)

    @JvmStatic
    val CONTROL_SEAT: RegistryObject<EntityType<ControlSeatEntity>> = ENTITIES.register("control_seat") {
        EntityType.Builder.of(
            ::ControlSeatEntity,
            MobCategory.MISC
        ).sized(.3f, .3f)
            .build(ResourceLocation.fromNamespaceAndPath(ValkyrienSkiesMod.MOD_ID, "control_seat").toString())
    }

    fun register(context: FMLJavaModLoadingContext) {
        ENTITIES.register(context.modEventBus)
    }
}