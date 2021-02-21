package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.enchantment.Enchantment
import java.lang.reflect.Field

object EnchantmentGenerator : Generator(
    "enchantments"
) {
    override fun generate() {
        for (enchantment in Registry.ENCHANTMENT) {
            val resourceIdentifier = Registry.ENCHANTMENT.getKey(enchantment)
            val enchantmentData = JsonObject()

            enchantmentData.addProperty("id", Registry.ENCHANTMENT.getId(enchantment))

            enchantment.descriptionId?.let {
                enchantmentData.addProperty("description_id", it)
            }
            enchantmentData.addProperty("rarity", enchantment.rarity.ordinal)

            enchantment.category?.let {
                enchantmentData.addProperty("category", it.name.toLowerCase())
            }
            val equipmentSlots = JsonArray()

            for (slot in enchantment.getSlots()) {
                slot?.let {
                    equipmentSlots.add(slot.name.toLowerCase())
                }
            }
            if (equipmentSlots.size() > 0) {
                enchantmentData.add("slots", equipmentSlots)
            }
            enchantmentData.addProperty("minimum_level", enchantment.minLevel)
            enchantmentData.addProperty("maximum_level", enchantment.maxLevel)

            data.add(resourceIdentifier.toString(), enchantmentData)
        }
    }

    private val ENCHANTMENT_SLOTS_FIELD: Field = Enchantment::class.java.getDeclaredField("slots")

    init {
        ENCHANTMENT_SLOTS_FIELD.isAccessible = true
    }

    private fun Enchantment.getSlots(): Array<EquipmentSlot?> {
        return ENCHANTMENT_SLOTS_FIELD.get(this) as Array<EquipmentSlot?>
    }
}

