package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.fluid.LavaFluid
import net.minecraft.fluid.WaterFluid
import net.minecraft.util.registry.Registry

object FluidGenerator : Generator(
    "fluids"
) {
    override fun generate() {
        for (fluid in Registry.FLUID) {
            val fluidData = JsonObject()
            val resourceIdentifier = Registry.FLUID.getId(fluid)
            fluidData.addProperty("bucket", Registry.ITEM.getRawId(fluid.bucketItem))

            fluid.defaultState

            if (fluid is LavaFluid) {
                fluidData.addProperty("drip_particle_type", Registry.PARTICLE_TYPE.getRawId(fluid.particle?.type))
            }
            if (fluid is WaterFluid) {
                fluidData.addProperty("drip_particle_type", Registry.PARTICLE_TYPE.getRawId(fluid.particle?.type))
            }
            data.add(resourceIdentifier.toString(), fluidData)
        }
    }

}
