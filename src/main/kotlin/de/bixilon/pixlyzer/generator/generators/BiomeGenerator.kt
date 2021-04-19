package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.ResourceLocation
import net.minecraft.util.math.BlockPos
import net.minecraft.world.biome.Biome

object BiomeGenerator : Generator(
    "biomes"
) {
    override fun generate() {
        for ((resourceLocation, id, biome) in getBiomes()) {
            val biomeData = JsonObject()
            biomeData.addProperty("id", id)
            biomeData.addProperty("depth", biome.baseHeight)
            biomeData.addProperty("scale", biome.heightVariation)
            biome.waterColor.let {
                if (it == 16777215) {
                    return@let
                }
                biomeData.addProperty("water_color", biome.waterColor)
            }

            biomeData.addProperty("temperature", biome.defaultTemperature)
            biomeData.addProperty("downfall", biome.rainfall)


            if (!biomeData.has("foliage_color_override")) {
                // calculate color overrider
                try {
                    biomeData.addProperty("foliage_color_override", FOLIAGE_COLOR_AT_METHOD!!.invoke(biome, null) as Int)
                } catch (exception: Exception) {
                }
            }
            biomeData["foliage_color_override"]?.let {
                if (it.asInt == 0) {
                    biomeData.remove("foliage_color_override")
                }
            }
            if (!biomeData.has("grass_color_override")) {
                try {
                    biomeData.addProperty("grass_color_override", GRASS_COLOR_OVERRIDE_METHOD!!.invoke(biome, null) as Int)
                } catch (exception: Exception) {
                }
            }

            biomeData.addProperty("sky_color", biome.getSkyColorByTemp(biome.defaultTemperature))

            val fixedName = fixResourceLocation(resourceLocation)

            if (fixedName != resourceLocation) {
                biomeData.addProperty("alternative_resource_locations", resourceLocation.toString())
            }

            data.add(fixedName.toString(), biomeData)
        }
    }


    private val FOLIAGE_COLOR_AT_METHOD = try {
        Biome::class.java.getMethod("getFoliageColorAtPos", BlockPos::class.java)
    } catch (exception: Exception) {
        null
    }
    private val GRASS_COLOR_OVERRIDE_METHOD = try {
        Biome::class.java.getMethod("getGrassColorAtPos", BlockPos::class.java)
    } catch (exception: Exception) {
        null
    }

    private fun getBiomes(): Set<Triple<ResourceLocation, Int, Biome>> {

        val ret: MutableSet<Triple<ResourceLocation, Int, Biome>> = mutableSetOf()

        for (biome in Biome.REGISTRY) {
            ret.add(Triple(Biome.REGISTRY.getNameForObject(biome)!!, Biome.REGISTRY.getIDForObject(biome), biome))
        }

        return ret
    }


    override fun test() {
        data["minecraft:ocean"].asJsonObject
        data["minecraft:taiga"].asJsonObject

        check(data["minecraft:swamp"].asJsonObject["foliage_color_override"].asInt == 6975545)
    }
}
