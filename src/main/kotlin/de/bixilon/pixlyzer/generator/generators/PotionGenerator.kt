package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.entity.effect.StatusEffectInstance
import net.minecraft.potion.Potion
import net.minecraft.util.registry.Registry

object PotionGenerator : Generator(
    "potions"
) {
    override fun generate() {
        for (potion in Registry.POTION) {
            val resourceLocation = Registry.POTION.getId(potion)
            val potionData = compound()

            potionData["id"] = Registry.POTION.getRawId(potion)

            (POTION_NAME_FIELD.get(potion) as String?)?.let {
                potionData["name"] = it
            }

            val effects = mutableListOf<Any>()

            for (effect in potion.getEffects()) {
                effects += effect.serialize()
            }
            if (effects.size > 0) {
                potionData["effects"] = effects
            }

            data[resourceLocation.toString()] = potionData
        }
    }

    val POTION_NAME_FIELD = getField(Potion::class.java, "baseName", "name")!!


    private fun StatusEffectInstance.serialize(): MutableMap<Any, Any> {
        val mobEffect = compound()

        effectType.let {
            mobEffect["effect"] = StatusEffectGenerator.STATUS_EFFECT_REGISTRY.getId(it).toString()
        }

        mobEffect["duration"] = duration
        mobEffect["amplifier"] = amplifier
        mobEffect["ambient"] = isAmbient
        mobEffect["no_counter"] = isPermanent
        mobEffect["visible"] = shouldShowParticles()
        mobEffect["showIcon"] = shouldShowIcon()



        return mobEffect
    }
}

