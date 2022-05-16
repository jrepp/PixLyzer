package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.item.EnumRarity
import java.util.*

object RarityGenerator : Generator(
    "rarities"
) {
    override fun generate() {
        for (rarity in EnumRarity.values()) {
            val rarityData = compound()
            rarityData.put("name", rarity.name.lowercase(Locale.getDefault()))
            rarityData.put("color", rarity.color.name.lowercase(Locale.getDefault()))

            data.put(rarity.ordinal.toString(), rarityData)
        }
    }
}
