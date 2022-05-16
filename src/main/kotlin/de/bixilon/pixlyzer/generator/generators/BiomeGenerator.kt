package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.asCompound
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.toInt
import net.minecraft.util.ResourceLocation
import net.minecraft.util.math.BlockPos
import net.minecraft.world.biome.Biome

object BiomeGenerator : Generator(
    "biomes"
) {
    override fun generate() {
        for ((resourceLocation, id, biome) in getBiomes()) {
            val biomeData = compound()
            biomeData.put("id", id)
            biomeData.put("depth", biome.baseHeight)
            biomeData.put("scale", biome.heightVariation)
            biome.waterColor.let {
                if (it == 16777215) {
                    return@let
                }
                biomeData.put("water_color", biome.waterColor)
            }

            biomeData.put("temperature", biome.defaultTemperature)
            biomeData.put("downfall", biome.rainfall)


            if (!biomeData.containsKey("foliage_color_override")) {
                // calculate color overrider
                try {
                    biomeData.put("foliage_color_override", FOLIAGE_COLOR_AT_METHOD!!.invoke(biome, null) as Int)
                } catch (exception: Exception) {
                }
            }
            biomeData["foliage_color_override"]?.let {
                if (it.toInt() == 0) {
                    biomeData.remove("foliage_color_override")
                }
            }
            if (!biomeData.containsKey("grass_color_override")) {
                try {
                    biomeData.put("grass_color_override", GRASS_COLOR_OVERRIDE_METHOD!!.invoke(biome, null) as Int)
                } catch (exception: Exception) {
                }
            }

            biomeData.put("sky_color", biome.getSkyColorByTemp(biome.defaultTemperature))

            val fixedName = fixResourceLocation(resourceLocation)

            if (fixedName != resourceLocation) {
                biomeData.put("alternative_resource_locations", resourceLocation.toString())
            }

            data.put(fixedName.toString(), biomeData)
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
        data["minecraft:ocean"].asCompound()
        data["minecraft:taiga"].asCompound()

        check(data["minecraft:swamp"].asCompound()["foliage_color_override"].toInt() == 6975545)
    }
}
