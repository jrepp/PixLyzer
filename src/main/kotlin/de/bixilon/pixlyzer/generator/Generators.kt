package de.bixilon.pixlyzer.generator


object Generators {
    val GENERATORS: List<Generator> = mutableListOf(
        BiomeGenerator,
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
    )
}
