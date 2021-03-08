package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.level.material.LavaFluid
import net.minecraft.world.level.material.WaterFluid

object FluidGenerator : Generator(
    "fluids"
) {
    override fun generate() {
        for (fluid in Registry.FLUID) {
            val fluidData = JsonObject()
            val resourceIdentifier = Registry.FLUID.getKey(fluid)
            fluidData.addProperty("bucket", Registry.ITEM.getId(fluid.bucket))

            fluid.defaultFluidState()

            if (fluid is LavaFluid) {
                fluidData.addProperty("drip_particle_type", Registry.PARTICLE_TYPE.getId(fluid.dripParticle?.type))
            }
            if (fluid is WaterFluid) {
                fluidData.addProperty("drip_particle_type", Registry.PARTICLE_TYPE.getId(fluid.dripParticle?.type))
            }
            data.add(resourceIdentifier.toString(), fluidData)
        }
    }

}
