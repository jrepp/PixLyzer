package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.enchantment.Enchantment
import net.minecraft.entity.EquipmentSlot
import net.minecraft.util.registry.Registry
import java.lang.reflect.Field

object EnchantmentGenerator : Generator(
    "enchantments"
) {
    override fun generate() {
        for (enchantment in Registry.ENCHANTMENT) {
            val resourceIdentifier = Registry.ENCHANTMENT.getId(enchantment)
            val enchantmentData = JsonObject()

            enchantmentData.addProperty("id", Registry.ENCHANTMENT.getRawId(enchantment))

            enchantment.translationKey?.let {
                enchantmentData.addProperty("description_id", it)
            }
            enchantmentData.addProperty("rarity", enchantment.weight.ordinal)

            enchantment.type?.let {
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
            enchantmentData.addProperty("minimum_level", enchantment.minimumLevel)
            enchantmentData.addProperty("maximum_level", enchantment.maximumLevel)

            data.add(resourceIdentifier.toString(), enchantmentData)
        }
    }

    private val ENCHANTMENT_SLOTS_FIELD: Field = Enchantment::class.java.getDeclaredField("slotTypes")

    init {
        ENCHANTMENT_SLOTS_FIELD.isAccessible = true
    }

    private fun Enchantment.getSlots(): Array<EquipmentSlot?> {
        return ENCHANTMENT_SLOTS_FIELD.get(this) as Array<EquipmentSlot?>
    }
}

