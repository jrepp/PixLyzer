package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.generator.generators.*
import de.bixilon.pixlyzer.generator.generators.enums.CreativeInventoryTabGenerator


object Generators {
    val GENERATORS: List<Generator> = mutableListOf(
        CreativeInventoryTabGenerator,
        EntityGenerator,
        MotiveGenerator,
        VersionGenerator,
        DimensionGenerator,
        BiomeGenerator,
        MaterialGenerator,
        BlockEntityGenerator,
        EnchantmentGenerator,
        RarityGenerator,
        LegacyBlockGenerator,
        BlockGenerator,

        PotionGenerator,
        SoundEventGenerator,
        FluidGenerator,
        VoxelShapeGenerator,
    )
}
