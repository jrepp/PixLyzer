package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.asCompound
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.toBoolean
import net.minecraft.util.ResourceLocation
import net.minecraft.world.DimensionType

object DimensionGenerator : Generator(
    "dimensions"
) {
    override fun generate() {
        for ((resourceLocation, id, dimension) in getDimensions()) {
            val dimensionData = compound()

            val worldProvider = dimension.createDimension()
            id?.let {
                dimensionData.put("id", id)
            }


            //dimensionData.addProperty("has_sky_light", worldProvider.hasSkyLight())
            val hasSkyLight = dimension == DimensionType.OVERWORLD
            dimensionData.put("has_sky_light", hasSkyLight)


            dimensionData.put("file_suffix", dimension.suffix)


            data.put(resourceLocation.toString(), dimensionData)
        }
    }


    private fun getDimensions(): MutableSet<Triple<ResourceLocation, Int?, DimensionType>> {
        val types: MutableSet<Triple<ResourceLocation, Int?, DimensionType>> = mutableSetOf()

        for (dimensionType in DimensionType.values()) {
            types.add(
                Triple(
                    ResourceLocation(dimensionType.getName()),
                    dimensionType.id,
                    dimensionType
                )
            )
        }

        return types
    }


    override fun test() {
        check(data["minecraft:overworld"].asCompound()["has_sky_light"].toBoolean())
        check(!data["minecraft:the_nether"].asCompound()["has_sky_light"].toBoolean())
        check(!data["minecraft:the_end"].asCompound()["has_sky_light"].toBoolean())
    }
}
