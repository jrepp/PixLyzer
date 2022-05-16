package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.potion.Potion

object PotionGenerator : Generator(
    "potions"
) {
    override fun generate() {
        for (potion in Potion.REGISTRY) {
            val resourceIdentifier = Potion.REGISTRY.getNameForObject(potion)
            val potionData = compound()

            potionData.put("id", Potion.REGISTRY.getIDForObject(potion))

            (POTION_NAME_FIELD.get(potion) as String?)?.let {
                potionData.put("name", it)
            }

            data.put(resourceIdentifier.toString(), potionData)
        }
    }

    val POTION_NAME_FIELD = getField(Potion::class.java, "baseName", "name")!!
}

