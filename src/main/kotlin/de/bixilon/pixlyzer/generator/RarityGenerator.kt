package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject
import net.minecraft.world.item.Rarity

object RarityGenerator : Generator(
    "rarities"
) {
    override fun generate() {
        for (rarity in Rarity.values()) {
            val rarityData = JsonObject()
            rarityData.addProperty("name", rarity.name.toLowerCase())
            rarityData.addProperty("color", rarity.color.name.toLowerCase())

            data.add(rarity.ordinal.toString(), rarityData)
        }
    }
}
