package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.registry.Registry
import java.io.FileNotFoundException

object ParticleGenerator : Generator(
    "particles"
) {
    override fun generate() {
        for (particleType in Registry.PARTICLE_TYPE) {
            val resourceLocation = Registry.PARTICLE_TYPE.getId(particleType)
            val particleData = compound()
            particleData["id"] = Registry.PARTICLE_TYPE.getRawId(particleType)

            // load render model
            try {
                particleData["render"] = Util.readJsonMinecraftResource("assets/${resourceLocation!!.namespace}/particles/${resourceLocation.path}.json")
            } catch (exception: FileNotFoundException) {
                println("Can not get model: $particleType")
            }

            if (particleType.shouldAlwaysSpawn()) {
                particleData["override_limiter"] = particleType.shouldAlwaysSpawn()
            }
            // ToDo type and meta data

            data[resourceLocation.toString()] = particleData
        }
    }
}
