package de.bixilon.pixlyzer.generator.generators.enums

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.world.biome.Biome

object BiomePrecipitationsGenerator : Generator(
    "biome_precipitations"
) {
    override fun generate() {
        for (biomeCategory in Biome.Precipitation.values()) {
            val biomeCategoryData = compound()
            biomeCategoryData["name"] = biomeCategory.name

            data[biomeCategory.ordinal.toString()] = biomeCategoryData
        }
    }

}
