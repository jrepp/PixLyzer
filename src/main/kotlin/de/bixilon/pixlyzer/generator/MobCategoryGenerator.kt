package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject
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
