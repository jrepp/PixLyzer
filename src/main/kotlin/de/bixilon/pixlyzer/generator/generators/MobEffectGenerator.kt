package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import java.lang.reflect.Field

object MobEffectGenerator : Generator(
    "mob effects",
    "mob_effect"
) {
    override fun generate() {
        for (mobEffect in Registry.MOB_EFFECT) {
            val resourceIdentifier = Registry.MOB_EFFECT.getKey(mobEffect)
            val mobEffectData = JsonObject()
            mobEffectData.addProperty("id", Registry.MOB_EFFECT.getId(mobEffect))

            mobEffectData.addProperty("category", mobEffect.category.name.toLowerCase()) // ToDo: add category color
            mobEffectData.addProperty("color", mobEffect.color)

            mobEffect.descriptionId?.let {
                mobEffectData.addProperty("description_id", it)
            }
            val modifiers = JsonObject()

            for ((attribute, modifier) in mobEffect.getModifiers()) {
                val modifierData = JsonObject()
                modifierData.addProperty("name", modifier.name.toLowerCase())
                modifierData.addProperty("uuid", modifier.id.toString())
                modifierData.addProperty("amount", modifier.amount)
                modifierData.addProperty("operation", modifier.operation.name.toLowerCase())

                modifiers.add(Registry.ATTRIBUTE.getKey(attribute).toString(), modifierData)
            }

            if (modifiers.size() > 0) {
                mobEffectData.add("modifiers", modifiers)
            }

            data.add(resourceIdentifier.toString(), mobEffectData)
        }
    }

    private val MOB_EFFECT_CATEGORY_FIELD: Field = MobEffect::class.java.getDeclaredField("category")
    private val MOB_EFFECT_MODIFIERS_FIELD: Field = MobEffect::class.java.getDeclaredField("attributeModifiers")

    init {
        MOB_EFFECT_CATEGORY_FIELD.isAccessible = true
        MOB_EFFECT_MODIFIERS_FIELD.isAccessible = true
    }

    private fun MobEffect.getCategory(): MobEffectCategory {
        return MOB_EFFECT_CATEGORY_FIELD.get(this) as MobEffectCategory
    }

    private fun MobEffect.getModifiers(): Map<Attribute, AttributeModifier> {
        return MOB_EFFECT_MODIFIERS_FIELD.get(this) as Map<Attribute, AttributeModifier>
    }

}
