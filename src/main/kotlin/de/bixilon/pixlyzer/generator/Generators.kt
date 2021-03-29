package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.generator.generators.*


object Generators {
    val GENERATORS: List<Generator> = mutableListOf(
        EntityGenerator,
        BiomeGenerator,
        MaterialGenerator,
        ItemGenerator,
        CreativeInventoryTabGenerator,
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


        VoxelShapeGenerator,
        ModelsGenerator,
    )
}
