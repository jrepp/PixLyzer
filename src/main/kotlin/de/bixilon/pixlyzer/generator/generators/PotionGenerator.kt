package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.effect.MobEffectInstance

object PotionGenerator : Generator(
    "potions"
) {
    override fun generate() {
        for (potion in Registry.POTION) {
            val resourceIdentifier = Registry.POTION.getKey(potion)
            val potionData = JsonObject()

            potionData.addProperty("id", Registry.POTION.getId(potion))

            potionData.addProperty("name", potion.getName(""))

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


    private fun MobEffectInstance.serialize(): JsonObject {
        val mobEffect = JsonObject()

        effect?.let {
            mobEffect.addProperty("effect", Registry.MOB_EFFECT.getKey(it).toString())
        }

        mobEffect.addProperty("duration", duration)
        mobEffect.addProperty("amplifier", amplifier)
        mobEffect.addProperty("ambient", isAmbient)
        mobEffect.addProperty("no_counter", isNoCounter)
        mobEffect.addProperty("visible", isVisible)
        mobEffect.addProperty("showIcon", showIcon())



        return mobEffect
    }
}

