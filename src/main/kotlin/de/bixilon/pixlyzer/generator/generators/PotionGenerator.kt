package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.potion.Potion

object PotionGenerator : Generator(
    "potions"
) {
    override fun generate() {
        for (potion in Potion.REGISTRY) {
            val resourceIdentifier = Potion.REGISTRY.getNameForObject(potion)
            val potionData = JsonObject()

            potionData.addProperty("id", Potion.REGISTRY.getIDForObject(potion))

            (POTION_NAME_FIELD.get(potion) as String?)?.let {
                potionData.addProperty("name", it)
            }

            data.add(resourceIdentifier.toString(), potionData)
        }
    }

    val POTION_NAME_FIELD = getField(Potion::class.java, "baseName", "name")!!
}

