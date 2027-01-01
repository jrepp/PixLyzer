package de.bixilon.pixlyzer.generator

import com.fasterxml.jackson.databind.ObjectMapper
import de.bixilon.pixlyzer.Access.call
import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.readStatic
import de.bixilon.pixlyzer.Names
import net.minecraft.SharedConstants
import net.minecraft.core.Registry
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.MapColor
import net.minecraft.ChatFormatting
import java.util.Locale

/** One entry per registry element, with its id and whatever [fill] adds. */
fun <T : Any> Registry<T>.generate(fill: Data.(T) -> Unit = {}): Data {
    val output = data()
    for (entry in this) {
        output[getKey(entry).toString()] = data("id" to getId(entry)).apply { fill(entry) }
    }
    return output
}

object SimpleGenerators {
    /** Sets and lists are different types in the binary file, and Minosoft expects sets here. */
    private fun Collection<Int>.sortedUnlessEmpty() = takeIf { it.isNotEmpty() }?.toSortedSet()

    fun version(): Data {
        val version = SharedConstants.getCurrentVersion()
        return data(
            "id" to version.id,
            "name" to version.name,
            "stable" to version.isStable,
            "world_version" to version.dataVersion.version,
            "protocol_version" to version.protocolVersion,
        )
    }

    fun features(): Data {
        val flags = FeatureFlags.REGISTRY.read<Map<ResourceLocation, Any>>("names").entries.sortedBy { it.key.toString() }
        val output = data()
        for ((index, entry) in flags.withIndex()) {
            output[entry.key.toString()] = data(
                "id" to index,
                "mask" to entry.value.read<Long>("mask"),
                "universe" to entry.value.read<Any>("universe").toString(),
            )
        }
        return output
    }

    fun argumentTypes() = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.generate()
    fun soundEvents() = BuiltInRegistries.SOUND_EVENT.generate()
    fun containerTypes() = BuiltInRegistries.MENU.generate()
    fun villagerTypes() = BuiltInRegistries.VILLAGER_TYPE.generate()
    fun catVariants() = BuiltInRegistries.CAT_VARIANT.generate { this["texture"] = it.texture().toString() }
    fun frogVariants() = BuiltInRegistries.FROG_VARIANT.generate { this["texture"] = it.texture().toString() }

    fun particles() = BuiltInRegistries.PARTICLE_TYPE.generate {
        val key = BuiltInRegistries.PARTICLE_TYPE.getKey(it)!!
        // Some particles, such as block particles, have no description on purpose.
        Block::class.java.getResourceAsStream("/assets/${key.namespace}/particles/${key.path}.json")?.use { stream ->
            this["render"] = ObjectMapper().readValue(stream, LinkedHashMap::class.java)
        }
        if (it.overrideLimiter) this["override_limiter"] = true
    }

    fun rarities(): Data {
        val output = data()
        for (rarity in Rarity.entries) {
            output[rarity.ordinal] = data("name" to rarity.name.lowercase(Locale.ROOT), "color" to rarity.read<ChatFormatting>("color").name.lowercase(Locale.ROOT))
        }
        return output
    }

    fun statistics() = BuiltInRegistries.STAT_TYPE.generate {
        this["unit"] = when (val registry = it.registry) {
            BuiltInRegistries.BLOCK -> "block"
            BuiltInRegistries.ITEM -> "item"
            BuiltInRegistries.ENTITY_TYPE -> "entity_type"
            BuiltInRegistries.CUSTOM_STAT -> "custom"
            else -> error("Unknown statistic unit: $registry")
        }
        it.map { stat -> stat.name }.takeIf { names -> names.isNotEmpty() }?.let { names -> this["sub_statistics"] = names.toSortedSet() }
    }

    fun villagerProfessions() = BuiltInRegistries.VILLAGER_PROFESSION.generate {
        it.requestedItems().map(BuiltInRegistries.ITEM::getId).sortedUnlessEmpty()?.let { ids -> this["requested_items"] = ids }
        it.secondaryPoi().map(BuiltInRegistries.BLOCK::getId).sortedUnlessEmpty()?.let { ids -> this["blocks"] = ids }
        it.workSound()?.let { sound -> this["work_sound"] = BuiltInRegistries.SOUND_EVENT.getId(sound) }
    }

    fun pointsOfInterest() = BuiltInRegistries.POINT_OF_INTEREST_TYPE.generate { type: PoiType ->
        this["matching_states"] = type.matchingStates().map(Block::getId).toSortedSet()
    }

    fun blockEntities() = BuiltInRegistries.BLOCK_ENTITY_TYPE.generate {
        it.read<Set<Block>>("validBlocks").map(BuiltInRegistries.BLOCK::getId).sortedUnlessEmpty()?.let { ids -> this["blocks"] = ids }
    }

    fun fluids() = BuiltInRegistries.FLUID.generate { fluid: Fluid ->
        BuiltInRegistries.ITEM.getId(fluid.bucket).let { if (it != 0) this["bucket"] = it }
        fluid.call<ParticleOptions?>("getDripParticle")?.let { this["drip_particle_type"] = BuiltInRegistries.PARTICLE_TYPE.getId(it.type) }
        this["class"] = Names.of(fluid::class.java)
    }

    fun misc(): Data {
        fun chances(field: String) = Blocks.FIRE.read<Map<Block, Int>>(field).mapKeys { BuiltInRegistries.BLOCK.getId(it.key) }.toSortedMap()
        val colors = MapColor::class.java.readStatic<Array<MapColor?>>("MATERIAL_COLORS")
        return data(
            "fire_burn_chances" to chances("igniteOdds"),
            "fire_spread_chances" to chances("burnOdds"),
            "fuel_time" to AbstractFurnaceBlockEntity.getFuel().mapKeys { (item, _): Map.Entry<Item, Int> -> BuiltInRegistries.ITEM.getId(item) }.toSortedMap(),
            "map_color" to List(64) { colors[it]?.col ?: -1 },
        )
    }

}
