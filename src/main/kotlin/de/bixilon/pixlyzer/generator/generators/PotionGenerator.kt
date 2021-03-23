package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.entity.effect.StatusEffectInstance
import net.minecraft.util.registry.Registry

object PotionGenerator : Generator(
    "potions"
) {
    override fun generate() {
        for (potion in Registry.POTION) {
            val resourceIdentifier = Registry.POTION.getId(potion)
            val potionData = JsonObject()

            potionData.addProperty("id", Registry.POTION.getRawId(potion))

            potionData.addProperty("name", potion.finishTranslationKey(""))

            val effects = JsonArray()

            for (effect in potion.effects) {
                effects.add(effect.serialize())
            }
            if (effects.size() > 0) {
                potionData.add("effects", effects)
            }

            data.add(resourceIdentifier.toString(), potionData)
        }
    }


    private fun StatusEffectInstance.serialize(): JsonObject {
        val mobEffect = JsonObject()

        effectType?.let {
            mobEffect.addProperty("effect", Registry.STATUS_EFFECT.getId(it).toString())
        }

        mobEffect.addProperty("duration", duration)
        mobEffect.addProperty("amplifier", amplifier)
        mobEffect.addProperty("ambient", isAmbient)
        mobEffect.addProperty("no_counter", isPermanent)
        mobEffect.addProperty("visible", shouldShowParticles())
        mobEffect.addProperty("showIcon", shouldShowIcon())



        return mobEffect
    }
}

