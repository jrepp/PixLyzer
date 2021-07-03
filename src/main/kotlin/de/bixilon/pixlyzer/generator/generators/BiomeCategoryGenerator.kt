package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.biome.Biome

object BiomeCategoryGenerator : Generator(
    "biome_categories"
) {
    override fun generate() {
        for (biomeCategory in Biome.Category.values()) {
            data[biomeCategory.ordinal] = mutableMapOf(
                "name" to biomeCategory.name
            )
        }
    }

}
