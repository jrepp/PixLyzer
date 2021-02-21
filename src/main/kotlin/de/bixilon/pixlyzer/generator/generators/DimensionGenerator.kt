package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry

object DimensionGenerator : Generator(
    "dimensions"
) {
    override fun generate() {
        for (dimension in Registry.DIMENSION_TYPE) {
            val resourceIdentifier = Registry.DIMENSION_TYPE.getKey(dimension)
            val dimensionData = JsonObject()
            dimensionData.addProperty("id", dimension.id)

            dimensionData.addProperty("has_sky_light", dimension.hasSkyLight())
            dimensionData.addProperty("file_suffix", dimension.fileSuffix)

            data.add(resourceIdentifier.toString(), dimensionData)
        }
    }
}
