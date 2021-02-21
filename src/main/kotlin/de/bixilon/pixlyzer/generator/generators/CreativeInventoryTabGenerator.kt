package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.item.CreativeModeTab
import java.lang.reflect.Field

object CreativeInventoryTabGenerator : Generator(
    "creative inventory tabs",
    "creative_inventory_tab",
) {
    override fun generate() {
        for (tab in CreativeModeTab.TABS) {
            val itemData = JsonObject()

            tab.getLanguageId()?.let {
                itemData.addProperty("language_id", it)
            }
            tab.recipeFolderName?.let {
                itemData.addProperty("recipe_folder_name", it)
            }
            itemData.addProperty("background_suffix", tab.backgroundSuffix)

            itemData.addProperty("can_scroll", tab.canScroll())
            itemData.addProperty("show_title", tab.showTitle())


            data.add(tab.id.toString(), itemData)
        }
    }

    val CATEGORY_ID_FIELD: Field = CreativeModeTab::class.java.getDeclaredField("id")
    private val CATEGORY_LANGUAGE_ID_FIELD = CreativeModeTab::class.java.getDeclaredField("langId")
    private val CATEGORY_BACKGROUND_SUFFIX_FIELD = CreativeModeTab::class.java.getDeclaredField("backgroundSuffix")
    private val CATEGORY_CAN_SCROLL_FIELD = CreativeModeTab::class.java.getDeclaredField("canScroll")
    private val CATEGORY_SHOW_TITLE_FIELD = CreativeModeTab::class.java.getDeclaredField("showTitle")

    init {
        CATEGORY_ID_FIELD.isAccessible = true
        CATEGORY_LANGUAGE_ID_FIELD.isAccessible = true
        CATEGORY_BACKGROUND_SUFFIX_FIELD.isAccessible = true
        CATEGORY_CAN_SCROLL_FIELD.isAccessible = true
        CATEGORY_SHOW_TITLE_FIELD.isAccessible = true
    }


    private fun CreativeModeTab.getId(): Int {
        return CATEGORY_ID_FIELD.getInt(this)
    }

    private fun CreativeModeTab.getLanguageId(): String? {
        return CATEGORY_LANGUAGE_ID_FIELD.get(this) as String?
    }

    private fun CreativeModeTab.getBackgroundSuffix(): String {
        return CATEGORY_BACKGROUND_SUFFIX_FIELD.get(this) as String
    }

    private fun CreativeModeTab.canScroll(): Boolean {
        return CATEGORY_CAN_SCROLL_FIELD.getBoolean(this)
    }

    private fun CreativeModeTab.showTitle(): Boolean {
        return CATEGORY_SHOW_TITLE_FIELD.getBoolean(this)
    }


}
