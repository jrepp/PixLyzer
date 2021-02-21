package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.data.BuiltinRegistries

object BiomeGenerator : Generator(
    "biomes"
) {
    override fun generate() {
        for (biome in BuiltinRegistries.BIOME) {
            val resourceIdentifier = BuiltinRegistries.BIOME.getKey(biome)
            val biomeData = JsonObject()
            biomeData.addProperty("id", BuiltinRegistries.BIOME.getId(biome))
            biomeData.addProperty("depth", biome.depth)
            biomeData.addProperty("scale", biome.scale)
            biomeData.addProperty("temperature", biome.baseTemperature)
            biomeData.addProperty("downfall", biome.downfall)
            biomeData.addProperty("water_color", biome.waterColor)
            biomeData.addProperty("water_fog_color", biome.waterFogColor)
            biomeData.addProperty("category", biome.biomeCategory.ordinal)
            biomeData.addProperty("precipitation", biome.precipitation.ordinal)

            biome.specialEffects?.let {
                biomeData.addProperty("fog_color", it.fogColor)
                biomeData.addProperty("water_color", it.waterColor)
                biomeData.addProperty("water_fog_color", it.waterFogColor)
                biomeData.addProperty("sky_color", it.skyColor)
                if (it.foliageColorOverride.isPresent) {
                    biomeData.addProperty("foliage_color_override", it.foliageColorOverride.get())
                }
                if (it.grassColorOverride.isPresent) {
                    biomeData.addProperty("grass_color_override", it.grassColorOverride.get())
                }
                it.grassColorModifier?.let {
                    biomeData.addProperty("grass_color_modifier", it.name.toLowerCase())
                }
                if (it.ambientLoopSoundEvent.isPresent) {
                    biomeData.addProperty("ambient_sound_event_loop", Registry.SOUND_EVENT.getId(it.ambientLoopSoundEvent.get()))
                }
                if (it.backgroundMusic.isPresent) {
                    biomeData.addProperty("background_music", Registry.SOUND_EVENT.getId(it.backgroundMusic.get().event))
                }
            }

            data.add(resourceIdentifier.toString(), biomeData)
        }
    }
}
