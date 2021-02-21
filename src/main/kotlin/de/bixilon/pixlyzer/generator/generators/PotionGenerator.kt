package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.effect.MobEffectInstance
import java.lang.reflect.Field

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


    private val MOB_EFFECT_INSTANCE_IS_SPLASH: Field = MobEffectInstance::class.java.getDeclaredField("splash")

    init {
        MOB_EFFECT_INSTANCE_IS_SPLASH.isAccessible = true
    }

    private fun MobEffectInstance.serialize(): JsonObject {
        val mobEffect = JsonObject()

        effect?.let {
            mobEffect.addProperty("effect", Registry.MOB_EFFECT.getKey(it).toString())
        }

        mobEffect.addProperty("duration", duration)
        mobEffect.addProperty("amplifier", amplifier)
        mobEffect.addProperty("splash", MOB_EFFECT_INSTANCE_IS_SPLASH.getBoolean(this))
        mobEffect.addProperty("ambient", isAmbient)
        mobEffect.addProperty("visible", isVisible)
        mobEffect.addProperty("showIcon", showIcon())


        return mobEffect
    }
}

