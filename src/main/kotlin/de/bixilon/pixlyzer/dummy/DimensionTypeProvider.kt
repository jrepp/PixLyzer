package de.bixilon.pixlyzer.dummy

import net.minecraft.world.level.dimension.DimensionType

object DimensionTypeProvider {
    val DIMENSION_TYPE_OVERWORLD_FIELD = DimensionType::class.java.getDeclaredField("DEFAULT_OVERWORLD")

    init {
        DIMENSION_TYPE_OVERWORLD_FIELD.isAccessible = true
    }

    val DIMENSION_TYPE_OVERWORLD = DIMENSION_TYPE_OVERWORLD_FIELD.get(null) as DimensionType
}
