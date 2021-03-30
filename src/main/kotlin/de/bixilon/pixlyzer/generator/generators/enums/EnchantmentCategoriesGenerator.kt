package de.bixilon.pixlyzer.generator.generators.enums

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.item.enchantment.EnchantmentCategory

object EnchantmentCategoriesGenerator : Generator(
    "enchantment_categories",
) {
    override fun generate() {
        for (category in EnchantmentCategory.values()) {
            val enchantmentCategoryData = JsonObject()

            enchantmentCategoryData.addProperty("name", category.name)

            data.add(category.ordinal.toString(), enchantmentCategoryData)
        }
    }
}
