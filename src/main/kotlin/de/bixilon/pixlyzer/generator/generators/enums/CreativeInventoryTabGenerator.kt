package de.bixilon.pixlyzer.generator.generators.enums

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.Item

object CreativeInventoryTabGenerator : Generator(
    "creative_inventory_tabs"
) {
    override fun generate() {
        for (tab in CreativeTabs.CREATIVE_TAB_ARRAY) {
            val itemData = JsonObject()

            itemData.addProperty("background_suffix", tab.backgroundImageName)

            itemData.addProperty("can_scroll", tab.hasScrollbar())

            itemData.addProperty("is_right_aligned", tab.isAlignedRight)
            itemData.addProperty("is_top_row", tab.isOnTopRow)
            itemData.addProperty("column", tab.column)
            itemData.addProperty("icon", Item.REGISTRY.getIDForObject(tab.createIcon().item))

            val enchantmentCategories = JsonArray()
            for (enchantmentCategory in tab.relevantEnchantmentTypes) {
                enchantmentCategories.add(enchantmentCategory.ordinal)
            }
            if (enchantmentCategories.size() > 0) {
                itemData.add("enchantment_categories", enchantmentCategories)
            }


            data.add(tab.index.toString(), itemData)
        }
    }
}
