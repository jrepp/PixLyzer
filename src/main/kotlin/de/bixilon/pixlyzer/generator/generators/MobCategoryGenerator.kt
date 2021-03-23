package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.entity.EntityCategory

object MobCategoryGenerator : Generator(
    "mob categories",
    "mob_categories"
) {
    override fun generate() {
        for (category in EntityCategory.values()) {
            val categoryData = JsonObject()

            categoryData.addProperty("max_instances_per_chunk", category.spawnCap)
            categoryData.addProperty("is_friendly", category.isPeaceful)
            categoryData.addProperty("is_persistent", category.isAnimal)
            categoryData.addProperty("name", category.name.toLowerCase())

            data.add(category.ordinal.toString(), categoryData)
        }
    }
}
