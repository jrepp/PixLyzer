package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.level.biome.Biome

object BiomeGenerator : Generator(
    "biomes"
) {
    override fun generate() {
        for (biome in Registry.BIOME) {
            val resourceIdentifier = Registry.BIOME.getKey(biome)
            val biomeData = JsonObject()
            biomeData.addProperty("id", Registry.BIOME.getId(biome))
            biome.descriptionId?.let {
                biomeData.addProperty("description_id", it)
            }
            biomeData.addProperty("depth", biome.depth)
            biomeData.addProperty("scale", biome.scale)
            biomeData.addProperty("temperature", biome.temperature)
            biomeData.addProperty("downfall", biome.downfall)
            biomeData.addProperty("water_color", biome.waterColor)
            biomeData.addProperty("water_fog_color", biome.waterFogColor)
            biomeData.addProperty("sky_color", SKY_COLOR_FIELD.getInt(biome))

            data.add(resourceIdentifier.toString(), biomeData)
        }
    }

    private val SKY_COLOR_FIELD = Biome::class.java.getDeclaredField("skyColor")

    init {
        SKY_COLOR_FIELD.isAccessible = true
    }
}
