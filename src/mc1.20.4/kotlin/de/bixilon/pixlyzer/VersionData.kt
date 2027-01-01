package de.bixilon.pixlyzer

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.write
import de.bixilon.pixlyzer.generator.Data
import de.bixilon.pixlyzer.generator.EffectGenerator
import de.bixilon.pixlyzer.generator.data
import de.bixilon.pixlyzer.generator.generate
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.DiggerItem
import net.minecraft.world.item.HorseArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.RecordItem
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.enchantment.EnchantmentCategory
import net.minecraft.world.scores.Scoreboard

/** What only works like this in Minecraft 1.20.4. */
object VersionData {
    fun prepare(level: ClientLevel, connection: ClientPacketListener, scoreboard: Scoreboard) = level.write("scoreboard", scoreboard)
    fun accessorId(accessor: EntityDataAccessor<*>): Int = accessor.id
    fun lootTable(type: EntityType<*>): String = type.defaultLootTable.toString()
    fun miningLevel(tier: Tier): Int = tier.level
    fun potionName(potion: Potion): String? = potion.read<String?>("name")
    fun effectKey(effect: MobEffectInstance): String = BuiltInRegistries.MOB_EFFECT.getKey(effect.effect).toString()

    fun attributes(entity: LivingEntity): Map<String, Double> = BuiltInRegistries.ATTRIBUTE
        .mapNotNull { attribute -> entity.attributes.getInstance(attribute)?.let { BuiltInRegistries.ATTRIBUTE.getKey(attribute).toString() to it.baseValue } }.toMap()

    fun effectAttributes(effect: MobEffect): Data = effect.attributeModifiers.entries.associateTo(data()) { (attribute, template) ->
        val modifier = template.create(1)
        BuiltInRegistries.ATTRIBUTE.getKey(attribute).toString() to data(
            "uuid" to modifier.id.toString(),
            "amount" to modifier.amount,
            "operation" to EffectGenerator.OPERATIONS[modifier.operation.ordinal],
        )
    }

    fun item(item: Item, data: Data) {
        if (item.maxStackSize != 64) data["max_stack_size"] = item.maxStackSize
        if (item.maxDamage > 0) data["max_damage"] = item.maxDamage
        if (item.isFireResistant) data["is_fire_resistant"] = true
        item.read<Enum<*>>("rarity").ordinal.let { if (it != 0) data["rarity"] = it }
        item.foodProperties?.let {
            data["food_properties"] = mapOf(
                "nutrition" to it.nutrition,
                "saturation_modifier" to it.saturationModifier,
                "is_meat" to it.isMeat,
                "can_always_eat" to it.canAlwaysEat(),
                "fast_food" to it.isFastFood,
            )
        }
        when (item) {
            is DiggerItem -> data["attack_damage"] = item.attackDamage
            is SwordItem -> data["attack_damage"] = item.damage
            is ArmorItem -> {
                data["defense"] = item.defense
                data["toughness"] = item.toughness
                data["armor_material"] = item.material.name
                data["knockback_resistance"] = item.material.knockbackResistance
            }
            is HorseArmorItem -> {
                data["horse_protection"] = item.protection
                data["horse_texture"] = item.texture.path
            }
            is RecordItem -> {
                data["analog_output"] = item.analogOutput
                data["sound"] = BuiltInRegistries.SOUND_EVENT.getId(item.sound)
            }
        }
    }

    fun enchantments(): Data = BuiltInRegistries.ENCHANTMENT.generate {
        this["translation_key"] = it.descriptionId
        this["rarity"] = it.rarity.ordinal
        this["slots"] = it.read<Array<EquipmentSlot>>("slots").map { slot -> slot.getName() }
        this["minimum_level"] = it.minLevel
        this["maximum_level"] = it.maxLevel
    }

    fun enchantmentTargets(): Data = EnchantmentCategory.entries.associateTo(data()) { it.ordinal.toString() to data("name" to it.name) }

    fun paintings(): Data = BuiltInRegistries.PAINTING_VARIANT.generate {
        this["width"] = it.width
        this["height"] = it.height
    }
}
