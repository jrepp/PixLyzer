package de.bixilon.pixlyzer

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.write
import de.bixilon.pixlyzer.generator.Data
import de.bixilon.pixlyzer.generator.EffectGenerator
import de.bixilon.pixlyzer.generator.data
import de.bixilon.pixlyzer.generator.generate
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.AnimalArmorItem
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.DiggerItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.scores.Scoreboard

/** What only works like this in Minecraft 1.21.1. */
object VersionData {
    private val LEVELS = listOf(
        BlockTags.INCORRECT_FOR_WOODEN_TOOL,
        BlockTags.INCORRECT_FOR_STONE_TOOL,
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
    )
    private val WEIGHTS = listOf(10, 5, 2, 1)

    fun prepare(level: ClientLevel, connection: ClientPacketListener, scoreboard: Scoreboard) = connection.write("scoreboard", scoreboard)
    fun accessorId(accessor: EntityDataAccessor<*>): Int = accessor.id
    fun lootTable(type: EntityType<*>): String = type.defaultLootTable.location().toString()
    fun potionName(potion: Potion): String? = potion.read<String?>("name")
    fun effectKey(effect: MobEffectInstance): String = effect.effect.registeredName

    /** Tiers lost their level. The blocks a tier can not mine still tell which one it is. */
    fun miningLevel(tier: Tier): Int = when (val tag = tier.incorrectBlocksForDrops) {
        BlockTags.INCORRECT_FOR_GOLD_TOOL -> 0
        else -> LEVELS.indexOf(tag).also { check(it >= 0) { "Unknown tier: $tag" } }
    }

    fun attributes(entity: LivingEntity): Map<String, Double> = BuiltInRegistries.ATTRIBUTE.holders().toList()
        .mapNotNull { attribute -> entity.attributes.getInstance(attribute)?.let { attribute.registeredName to it.baseValue } }.toMap()

    fun effectAttributes(effect: MobEffect): Data = effect.read<Map<Holder<*>, Any>>("attributeModifiers").entries.associateTo(data()) { (attribute, template) ->
        // Same amplifier as in the data of older versions.
        attribute.registeredName to data(
            "id" to template.read<Any>("id").toString(),
            "amount" to template.read<Double>("amount") * 2,
            "operation" to EffectGenerator.OPERATIONS[template.read<Enum<*>>("operation").ordinal],
        )
    }

    fun item(item: Item, data: Data) {
        val components = item.components()
        if (item.defaultMaxStackSize != 64) data["max_stack_size"] = item.defaultMaxStackSize
        components[DataComponents.MAX_DAMAGE]?.let { data["max_damage"] = it }
        if (components.has(DataComponents.FIRE_RESISTANT)) data["is_fire_resistant"] = true
        components[DataComponents.RARITY]?.ordinal?.let { if (it != 0) data["rarity"] = it }
        components[DataComponents.FOOD]?.let {
            data["food_properties"] = mapOf(
                "nutrition" to it.nutrition(),
                "saturation_modifier" to if (it.nutrition() == 0) 0.0f else it.saturation() / (it.nutrition() * 2.0f),
                "can_always_eat" to it.canAlwaysEat(),
                "fast_food" to (it.eatDurationTicks() < 32),
            )
        }
        components[DataComponents.JUKEBOX_PLAYABLE]?.let {
            val song = GameRegistries.ALL.registryOrThrow(Registries.JUKEBOX_SONG).getOrThrow(it.song().key())
            data["class"] = "MusicDiscItem" // it has no class of its own anymore
            data["analog_output"] = song.comparatorOutput()
            data["sound"] = BuiltInRegistries.SOUND_EVENT.getId(song.soundEvent().value())
        }
        when (item) {
            is DiggerItem, is SwordItem -> data["attack_damage"] = components[DataComponents.ATTRIBUTE_MODIFIERS]!!.modifiers()
                .single { it.attribute() == Attributes.ATTACK_DAMAGE }.modifier().amount().toFloat()
            is AnimalArmorItem -> {
                data["horse_protection"] = item.defense
                data["horse_texture"] = item.texture.path
            }
            is ArmorItem -> {
                data["defense"] = item.defense
                data["toughness"] = item.toughness
                data["armor_material"] = item.material.unwrapKey().get().location().path
                data["knockback_resistance"] = item.material.value().knockbackResistance()
            }
        }
    }

    /** The server sends these since 1.21. The vanilla ones are listed for data that refers to them. */
    fun enchantments(): Data = GameRegistries.ALL.registryOrThrow(Registries.ENCHANTMENT).generate {
        this["translation_key"] = (it.description().contents as TranslatableContents).key
        this["rarity"] = WEIGHTS.indexOf(it.weight)
        this["slots"] = EquipmentSlot.entries.filter { slot -> it.definition().slots().any { group -> group.test(slot) } }.map { slot -> slot.getName() }
        this["minimum_level"] = it.minLevel
        this["maximum_level"] = it.maxLevel
    }

    fun enchantmentTargets(): Data = data()

    /** Counted in blocks since 1.21, in pixels before. The format keeps pixels. */
    fun paintings(): Data = GameRegistries.ALL.registryOrThrow(Registries.PAINTING_VARIANT).generate {
        this["width"] = it.width() * 16
        this["height"] = it.height() * 16
    }
}
