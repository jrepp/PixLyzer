package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.generator.generators.*


object Generators {
    val GENERATORS: List<Generator> = mutableListOf(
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
        EntityGenerator,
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
        BiomePrecipationsGenerator,
        FluidGenerator,


        VoxelShapeGenerator,
        ModelsGenerator,
    )
}
