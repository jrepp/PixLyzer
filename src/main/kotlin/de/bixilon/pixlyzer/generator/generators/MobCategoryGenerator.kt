package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.entity.MobCategory

object MobCategoryGenerator : Generator(
    "mob categories",
    "mob_categories"
) {
    override fun generate() {
        for (category in MobCategory.values()) {
            val categoryData = JsonObject()

            categoryData.addProperty("max_instances_per_chunk", category.maxInstancesPerChunk)
            categoryData.addProperty("is_friendly", category.isFriendly)
            categoryData.addProperty("is_persistent", category.isPersistent)
            categoryData.addProperty("name", category.name.toLowerCase())

            data.add(category.ordinal.toString(), categoryData)
        }
    }
}
