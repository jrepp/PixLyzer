package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.ResourceLocation
import net.minecraft.world.DimensionType

object DimensionGenerator : Generator(
    "dimensions"
) {
    override fun generate() {
        for ((resourceLocation, id, dimension) in getDimensions()) {
            val dimensionData = JsonObject()

            val worldProvider = dimension.createDimension()
            id?.let {
                dimensionData.addProperty("id", id)
            }


            //dimensionData.addProperty("has_sky_light", worldProvider.hasSkyLight())
            val hasSkyLight = dimension == DimensionType.OVERWORLD
            dimensionData.addProperty("has_sky_light", hasSkyLight)


            dimensionData.addProperty("file_suffix", dimension.suffix)


            data.add(resourceLocation.toString(), dimensionData)
        }
    }


    private fun getDimensions(): MutableSet<Triple<ResourceLocation, Int?, DimensionType>> {
        val types: MutableSet<Triple<ResourceLocation, Int?, DimensionType>> = mutableSetOf()

        for (dimensionType in DimensionType.values()) {
            types.add(Triple(
                ResourceLocation(dimensionType.getName()),
                dimensionType.id,
                dimensionType
            ))
        }

        return types
    }


    override fun test() {
        check(data["minecraft:overworld"].asJsonObject["has_sky_light"].asBoolean)
        check(!data["minecraft:the_nether"].asJsonObject["has_sky_light"].asBoolean)
        check(!data["minecraft:the_end"].asJsonObject["has_sky_light"].asBoolean)
    }
}
