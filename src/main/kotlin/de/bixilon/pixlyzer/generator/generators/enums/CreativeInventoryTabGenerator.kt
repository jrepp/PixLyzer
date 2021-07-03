package de.bixilon.pixlyzer.generator.generators.enums

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.item.ItemGroup
import net.minecraft.util.registry.Registry
import java.lang.reflect.Field

object CreativeInventoryTabGenerator : Generator(
    "creative_inventory_tabs"
) {
    override fun generate() {
        for (tab in ItemGroup.GROUPS) {
            val itemData = compound()

            tab.getLanguageId()?.let {
                itemData["translation_key"] = it
            }
            tab.name?.let {
                itemData["recipe_folder_name"] = it
            }
            itemData["background_suffix"] = tab.texture

            itemData["can_scroll"] = tab.canScroll()
            itemData["show_title"] = tab.showTitle()

            itemData["is_right_aligned"] = tab.isSpecial
            itemData["is_top_row"] = tab.isTopRow
            itemData["column"] = tab.column
            itemData["icon"] = Registry.ITEM.getRawId(tab.createIcon().item)

            val enchantmentCategories = mutableListOf<Int>()
            for (enchantmentCategory in tab.enchantments) {
                enchantmentCategories.add(enchantmentCategory.ordinal)
            }
            if (enchantmentCategories.size > 0) {
                itemData["enchantment_categories"] = enchantmentCategories.toSortedSet()
            }



            data[tab.getRawId().toString()] = itemData
        }
    }

    val CATEGORY_ID_FIELD: Field = ItemGroup::class.java.getDeclaredField("index")
    private val CATEGORY_LANGUAGE_ID_FIELD = ItemGroup::class.java.getDeclaredField("id")
    private val CATEGORY_BACKGROUND_SUFFIX_FIELD = ItemGroup::class.java.getDeclaredField("texture")
    private val CATEGORY_CAN_SCROLL_FIELD = ItemGroup::class.java.getDeclaredField("scrollbar")
    private val CATEGORY_SHOW_TITLE_FIELD = getField(ItemGroup::class.java, "renderName", "tooltip")!!

    init {
        CATEGORY_ID_FIELD.isAccessible = true
        CATEGORY_LANGUAGE_ID_FIELD.isAccessible = true
        CATEGORY_BACKGROUND_SUFFIX_FIELD.isAccessible = true
        CATEGORY_CAN_SCROLL_FIELD.isAccessible = true
    }


    private fun ItemGroup.getRawId(): Int {
        return CATEGORY_ID_FIELD.getInt(this)
    }

    private fun ItemGroup.getLanguageId(): String? {
        return CATEGORY_LANGUAGE_ID_FIELD.get(this) as String?
    }

    private fun ItemGroup.getBackgroundSuffix(): String {
        return CATEGORY_BACKGROUND_SUFFIX_FIELD.get(this) as String
    }

    private fun ItemGroup.canScroll(): Boolean {
        return CATEGORY_CAN_SCROLL_FIELD.getBoolean(this)
    }

    private fun ItemGroup.showTitle(): Boolean {
        return CATEGORY_SHOW_TITLE_FIELD.getBoolean(this)
    }


}
