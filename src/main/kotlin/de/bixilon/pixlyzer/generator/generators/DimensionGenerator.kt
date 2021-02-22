package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.level.dimension.DimensionType
import java.lang.reflect.Modifier
import java.util.*

object DimensionGenerator : Generator(
    "dimensions"
) {
    override fun generate() {
        // val registry = Registry.REGISTRY.get(Registry.DIMENSION_TYPE_REGISTRY.location()) as Registry<DimensionType>
        for (dimension in getDimensions()) {
            val dimensionData = JsonObject()

            dimensionData.addProperty("file_suffix", dimension.fileSuffix)
            (FIXED_TIME_FIELD.get(dimension) as OptionalLong?)?.let {
                if (it.isPresent) {
                    dimensionData.addProperty("fixed_time", it.asLong)
                }
            }
            dimensionData.addProperty("has_sky_light", dimension.hasSkyLight())
            dimensionData.addProperty("has_ceiling", dimension.hasCeiling())
            dimensionData.addProperty("ultra_warm", dimension.ultraWarm())
            dimensionData.addProperty("natural", dimension.natural())
            dimensionData.addProperty("coordinate_scale", dimension.coordinateScale())
            dimensionData.addProperty("create_dragon_fight", dimension.createDragonFight())
            dimensionData.addProperty("piglin_safe", dimension.piglinSafe())
            dimensionData.addProperty("bed_works", dimension.bedWorks())
            dimensionData.addProperty("respawn_anchor_works", dimension.respawnAnchorWorks())
            dimensionData.addProperty("has_raids", dimension.hasRaids())
            dimensionData.addProperty("min_y", dimension.minY())
            dimensionData.addProperty("height", dimension.height())
            dimensionData.addProperty("logical_height", dimension.logicalHeight())
            dimensionData.addProperty("infiniburn", dimension.infiniburn().toString())
            dimensionData.addProperty("effects_location", dimension.effectsLocation().toString())
            dimensionData.addProperty("ambient_light", AMBIENT_LIGHT_FIELD.getFloat(dimension))

            data.add(dimension.effectsLocation().toString(), dimensionData)
        }
    }

    private val FIXED_TIME_FIELD = DimensionType::class.java.getDeclaredField("fixedTime")
    private val AMBIENT_LIGHT_FIELD = DimensionType::class.java.getDeclaredField("ambientLight")

    init {
        FIXED_TIME_FIELD.isAccessible = true
        AMBIENT_LIGHT_FIELD.isAccessible = true
    }

    private fun getDimensions(): List<DimensionType> {
        val types: MutableList<DimensionType> = mutableListOf()

        for (field in DimensionType::class.java.declaredFields) {
            if (field.type != DimensionType::class.java) {
                continue
            }
            if (!Modifier.isStatic(field.modifiers)) {
                continue
            }
            field.isAccessible = true
            types.add(field.get(null) as DimensionType)
        }

        return types
    }
}
