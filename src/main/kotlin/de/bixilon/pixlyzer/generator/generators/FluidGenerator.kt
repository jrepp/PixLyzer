package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.realName
import net.minecraft.fluid.EmptyFluid
import net.minecraft.fluid.LavaFluid
import net.minecraft.fluid.WaterFluid
import net.minecraft.util.registry.Registry

object FluidGenerator : Generator(
    "fluids"
) {
    override fun generate() {
        for (fluid in Registry.FLUID) {
            val fluidData = compound()
            val resourceLocation = Registry.FLUID.getId(fluid)

            fluidData["id"] = Registry.FLUID.getRawId(fluid)

            Registry.ITEM.getRawId(fluid.bucketItem).let {
                if (it == 0) {
                    return@let
                }
                fluidData["bucket"] = it
            }

            fluid.defaultState

            when (fluid) {
                is LavaFluid -> {
                    fluidData["drip_particle_type"] = Registry.PARTICLE_TYPE.getRawId(fluid.particle?.type)
                }
                is WaterFluid -> {
                    fluidData["drip_particle_type"] = Registry.PARTICLE_TYPE.getRawId(fluid.particle?.type)
                }
                is EmptyFluid -> {
                }
                else -> {
                    TODO("Unknown fluid: $fluid")
                }
            }

            fluidData["class"] = fluid::class.java.realName

            data[resourceLocation.toString()] = fluidData
        }
    }

}
