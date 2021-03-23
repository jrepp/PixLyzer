package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.item.ItemGroup
import java.lang.reflect.Field

object CreativeInventoryTabGenerator : Generator(
    "creative inventory tabs",
    "creative_inventory_tab",
) {
    override fun generate() {
        for (tab in ItemGroup.GROUPS) {
            val itemData = JsonObject()

            tab.getLanguageId()?.let {
                itemData.addProperty("language_id", it)
            }
            tab.name?.let {
                itemData.addProperty("recipe_folder_name", it)
            }
            itemData.addProperty("background_suffix", tab.texture)

            itemData.addProperty("can_scroll", tab.canScroll())
            itemData.addProperty("show_title", tab.showTitle())


            data.add(tab.id.toString(), itemData)
        }
    }

    val CATEGORY_ID_FIELD: Field = ItemGroup::class.java.getDeclaredField("index")
    private val CATEGORY_LANGUAGE_ID_FIELD = ItemGroup::class.java.getDeclaredField("id")
    private val CATEGORY_BACKGROUND_SUFFIX_FIELD = ItemGroup::class.java.getDeclaredField("texture")
    private val CATEGORY_CAN_SCROLL_FIELD = ItemGroup::class.java.getDeclaredField("scrollbar")
    private val CATEGORY_SHOW_TITLE_FIELD = ItemGroup::class.java.getDeclaredField("tooltip")

    init {
        CATEGORY_ID_FIELD.isAccessible = true
        CATEGORY_LANGUAGE_ID_FIELD.isAccessible = true
        CATEGORY_BACKGROUND_SUFFIX_FIELD.isAccessible = true
        CATEGORY_CAN_SCROLL_FIELD.isAccessible = true
        CATEGORY_SHOW_TITLE_FIELD.isAccessible = true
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
