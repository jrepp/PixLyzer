package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.generator.generators.*
import de.bixilon.pixlyzer.generator.generators.enums.CreativeInventoryTabGenerator
import de.bixilon.pixlyzer.generator.generators.enums.EnchantmentCategoriesGenerator


object Generators {
    val GENERATORS: List<Generator> = mutableListOf(
        EntityGenerator,
        BiomeGenerator,
        MaterialGenerator,
        ItemGenerator,
        MobEffectGenerator,
        EnchantmentGenerator,
        PotionGenerator,
        MotiveGenerator,
        DimensionGenerator,
        BlockGenerator,
        RarityGenerator,
        MobCategoryGenerator,
        ParticleGenerator,
        BlockEntityGenerator,
        StatisticsGenerator,
        VersionGenerator,
        VillagerTypeGenerator,
        PointOfInterestGenerator,
        VillagerProfessionGenerator,
        MenuTypeGenerator,
        SoundEventGenerator,
        BiomeCategoryGenerator,
        BiomePrecipitationsGenerator,
        FluidGenerator,


        CreativeInventoryTabGenerator,
        EnchantmentCategoriesGenerator,


        VoxelShapeGenerator,
        ModelsGenerator,
    )
}
