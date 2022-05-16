package de.bixilon.pixlyzer.generator.generators.enums

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.Item

object CreativeInventoryTabGenerator : Generator(
    "creative_inventory_tabs"
) {
    override fun generate() {
        for (tab in CreativeTabs.CREATIVE_TAB_ARRAY) {
            val itemData = compound()

            itemData.put("background_suffix", tab.backgroundImageName)

            itemData.put("can_scroll", tab.hasScrollbar())

            itemData.put("is_right_aligned", tab.isAlignedRight)
            itemData.put("is_top_row", tab.isOnTopRow)
            itemData.put("column", tab.column)
            itemData.put("icon", Item.REGISTRY.getIDForObject(tab.createIcon().item))

            val enchantmentCategories = mutableListOf<Any>()
            for (enchantmentCategory in tab.relevantEnchantmentTypes) {
                enchantmentCategories.add(enchantmentCategory.ordinal)
            }
            if (enchantmentCategories.size > 0) {
                itemData.put("enchantment_categories", enchantmentCategories)
            }


            data.put(tab.index.toString(), itemData)
        }
    }
}
