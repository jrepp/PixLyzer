package de.bixilon.pixlyzer.generator

typealias Data = MutableMap<Any, Any>

fun data(vararg entries: Pair<Any, Any>): Data = linkedMapOf(*entries)

object Generators {
    /** In the order they run. Blocks need the ids of the sound groups, and shapes are collected from the blocks. */
    val ALL: List<Pair<String, () -> Data>> = listOf(
        "version" to SimpleGenerators::version,
        "features" to SimpleGenerators::features,
        "argument_type" to SimpleGenerators::argumentTypes,
        "sound_events" to SimpleGenerators::soundEvents,
        "sound_groups" to SoundGroups::generate,
        "variant/cat" to SimpleGenerators::catVariants,
        "variant/frog" to SimpleGenerators::frogVariants,
        "container_types" to SimpleGenerators::containerTypes,
        "particles" to SimpleGenerators::particles,
        "rarities" to SimpleGenerators::rarities,
        "statistics" to SimpleGenerators::statistics,
        "villager_types" to SimpleGenerators::villagerTypes,
        "villager_professions" to SimpleGenerators::villagerProfessions,
        "points_of_interest" to SimpleGenerators::pointsOfInterest,
        "block_entities" to SimpleGenerators::blockEntities,
        "misc" to SimpleGenerators::misc,
        "entity_data_data_types" to EntityGenerator::dataTypes,
        "entities" to EntityGenerator::generate,
        "status_effects" to EffectGenerator::effects,
        "potions" to EffectGenerator::potions,
        "enchantments" to { de.bixilon.pixlyzer.VersionData.enchantments() },
        "enchantment_targets" to { de.bixilon.pixlyzer.VersionData.enchantmentTargets() },
        "motives" to { de.bixilon.pixlyzer.VersionData.paintings() },
        "fluids" to SimpleGenerators::fluids,
        "items" to ItemGenerator::generate,
        "blocks" to BlockGenerator::generate,
        "shapes" to Shapes::generate,
    )
}
