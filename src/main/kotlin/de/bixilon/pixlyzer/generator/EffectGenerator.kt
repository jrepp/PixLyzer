package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.VersionData
import net.minecraft.core.registries.BuiltInRegistries

object EffectGenerator {
    val OPERATIONS = listOf("addition", "multiply_base", "multiply_total")

    fun effects() = BuiltInRegistries.MOB_EFFECT.generate { effect ->
        this["color"] = effect.color
        this["translation_key"] = effect.descriptionId
        VersionData.effectAttributes(effect).let { if (it.isNotEmpty()) this["attributes"] = it }
    }

    fun potions() = BuiltInRegistries.POTION.generate { potion ->
        VersionData.potionName(potion)?.let { this["name"] = it }
        val effects = potion.effects.map {
            mapOf(
                "effect" to VersionData.effectKey(it),
                "duration" to it.duration,
                "amplifier" to it.amplifier,
                "ambient" to it.isAmbient,
                "visible" to it.isVisible,
                "showIcon" to it.showIcon(),
            )
        }
        if (effects.isNotEmpty()) this["effects"] = effects
    }
}
