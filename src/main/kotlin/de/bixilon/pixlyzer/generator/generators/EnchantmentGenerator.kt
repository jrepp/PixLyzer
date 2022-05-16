package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.enchantment.Enchantment
import net.minecraft.inventory.EntityEquipmentSlot
import java.lang.reflect.Field
import java.util.*

object EnchantmentGenerator : Generator(
    "enchantments"
) {
    override fun generate() {
        for (enchantment in Enchantment.REGISTRY) {
            val resourceIdentifier = Enchantment.REGISTRY.getNameForObject(enchantment)
            val enchantmentData = compound()

            enchantmentData.put("id", Enchantment.REGISTRY.getIDForObject(enchantment))

            enchantment.name?.let { // ToDo
                enchantmentData.put("translation_key", it)
            }
            enchantmentData.put("rarity", (ENCHANTMENT_RARITY_FIELD.get(enchantment) as Enum<*>).ordinal)

            enchantment.type?.let {
                enchantmentData.put("category", it.name.lowercase(Locale.getDefault()))
            }
            val equipmentSlots = mutableListOf<Any>()

            for (slot in enchantment.getSlots()) {
                slot?.let {
                    equipmentSlots.add(slot.name.lowercase(Locale.getDefault()))
                }
            }
            if (equipmentSlots.size > 0) {
                enchantmentData.put("slots", equipmentSlots)
            }
            enchantmentData.put("minimum_level", ENCHANTMENT_MINIMUM_LEVEL_METHOD.invoke(enchantment) as Int)
            enchantmentData.put("maximum_level", ENCHANTMENT_MAXIMUM_LEVEL_METHOD.invoke(enchantment) as Int)

            data.put(resourceIdentifier.toString(), enchantmentData)
        }
    }

    private val ENCHANTMENT_SLOTS_FIELD: Field = Enchantment::class.java.getDeclaredField("applicableEquipmentTypes")
    private val ENCHANTMENT_RARITY_FIELD: Field = getField(Enchantment::class.java, "rarity", "weight")!!

    private val ENCHANTMENT_MINIMUM_LEVEL_METHOD = try {
        Enchantment::class.java.getMethod("getMinimumLevel")
    } catch (exception: Exception) {
        Enchantment::class.java.getMethod("getMinLevel")
    }
    private val ENCHANTMENT_MAXIMUM_LEVEL_METHOD = try {
        Enchantment::class.java.getMethod("getMaximumLevel")
    } catch (exception: Exception) {
        Enchantment::class.java.getMethod("getMaxLevel")
    }

    init {
        ENCHANTMENT_SLOTS_FIELD.isAccessible = true
    }

    private fun Enchantment.getSlots(): Array<EntityEquipmentSlot?> {
        return ENCHANTMENT_SLOTS_FIELD.get(this) as Array<EntityEquipmentSlot?>
    }

}

