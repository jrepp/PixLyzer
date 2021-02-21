package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject
import net.minecraft.core.Registry

object ParticleGenerator : Generator(
    "particles"
) {
    override fun generate() {
        for (particleType in Registry.PARTICLE_TYPE) {
            val resourceIdentifier = Registry.PARTICLE_TYPE.getKey(particleType)
            val particleData = JsonObject()
            particleData.addProperty("id", Registry.PARTICLE_TYPE.getId(particleType))
            if (particleType.overrideLimiter) {
                particleData.addProperty("override_limiter", particleType.overrideLimiter)
            }
            // ToDo type and meta data

            data.add(resourceIdentifier.toString(), particleData)
        }
    }
}
