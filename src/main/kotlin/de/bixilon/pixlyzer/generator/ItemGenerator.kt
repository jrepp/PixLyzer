package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.readStatic
import de.bixilon.pixlyzer.Names
import de.bixilon.pixlyzer.VersionData
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.BucketItem
import net.minecraft.world.item.DyeItem
import net.minecraft.world.item.ShovelItem
import net.minecraft.world.item.SpawnEggItem
import net.minecraft.world.item.TieredItem
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid

object ItemGenerator {
    private val STRIPPABLES = AxeItem::class.java.readStatic<Map<Block, Block>>("STRIPPABLES")
        .entries.associate { (from, to) -> BuiltInRegistries.BLOCK.getId(from) to BuiltInRegistries.BLOCK.getId(to) }.toSortedMap()
    private val FLATTENABLES = ShovelItem::class.java.readStatic<Map<Block, BlockState>>("FLATTENABLES")
        .entries.associate { (from, to) -> BuiltInRegistries.BLOCK.getId(from) to Block.getId(to) }.toSortedMap()

    fun generate() = BuiltInRegistries.ITEM.generate { item ->
        if (!item.isComplex) this["is_complex"] = false
        this["translation_key"] = item.descriptionId
        Names.of(item::class.java).let { if (it != "Item") this["class"] = it }

        if (item is BlockItem) this["block"] = BuiltInRegistries.BLOCK.getId(item.block)
        if (item is TieredItem) {
            this["uses"] = item.tier.uses
            this["speed"] = item.tier.speed
            this["attack_damage_bonus"] = item.tier.attackDamageBonus
            this["enchantment_value"] = item.tier.enchantmentValue
            this["level"] = VersionData.miningLevel(item.tier)
        }
        if (item is AxeItem) this["strippables_blocks"] = STRIPPABLES
        if (item is ShovelItem) this["flattenables_block_states"] = FLATTENABLES
        if (item is BucketItem) {
            this["bucked_fluid_type"] = BuiltInRegistries.FLUID.getId(item.read<Fluid>("content")) // the typo is part of the format
        }
        if (item is DyeItem) this["dye_color"] = item.dyeColor.getName()
        if (item is SpawnEggItem) {
            this["spawn_egg_color_1"] = item.getColor(0)
            this["spawn_egg_color_2"] = item.getColor(1)
            this["spawn_egg_entity_type"] = BuiltInRegistries.ENTITY_TYPE.getId(item.read<EntityType<*>>("defaultType"))
        }
        VersionData.item(item, this)
    }

}
