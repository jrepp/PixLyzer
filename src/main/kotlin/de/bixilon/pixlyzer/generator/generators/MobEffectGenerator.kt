package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.entity.attribute.EntityAttribute
import net.minecraft.entity.attribute.EntityAttributeModifier
import net.minecraft.entity.effect.StatusEffect
import net.minecraft.entity.effect.StatusEffectType
import net.minecraft.util.registry.Registry
import java.lang.reflect.Field

object MobEffectGenerator : Generator(
    "mob effects",
    "mob_effect"
) {
    override fun generate() {
        for (mobEffect in Registry.STATUS_EFFECT) {
            val resourceIdentifier = Registry.STATUS_EFFECT.getId(mobEffect)
            val mobEffectData = JsonObject()
            mobEffectData.addProperty("id", Registry.STATUS_EFFECT.getRawId(mobEffect))

            mobEffectData.addProperty("category", mobEffect.type.name.toLowerCase()) // ToDo: add category color
            mobEffectData.addProperty("color", mobEffect.color)

            mobEffect.translationKey?.let {
                mobEffectData.addProperty("description_id", it)
            }
            val modifiers = JsonObject()

            for ((attribute, modifier) in mobEffect.getModifiers()) {
                val modifierData = JsonObject()
                modifierData.addProperty("name", modifier.name.toLowerCase())
                modifierData.addProperty("uuid", modifier.id.toString())
                modifierData.addProperty("amount", modifier.amount)
                modifierData.addProperty("operation", modifier.operation.name.toLowerCase())

                modifiers.add(EntityGenerator.getKeyFromMobEffect(attribute), modifierData)
            }

            if (modifiers.size() > 0) {
                mobEffectData.add("modifiers", modifiers)
            }

            data.add(resourceIdentifier.toString(), mobEffectData)
        }
    }

    private val MOB_EFFECT_CATEGORY_FIELD: Field = StatusEffect::class.java.getDeclaredField("type")
    private val MOB_EFFECT_MODIFIERS_FIELD: Field = StatusEffect::class.java.getDeclaredField("attributeModifiers")

    init {
        MOB_EFFECT_CATEGORY_FIELD.isAccessible = true
        MOB_EFFECT_MODIFIERS_FIELD.isAccessible = true
    }

    private fun StatusEffect.getCategory(): StatusEffectType {
        return MOB_EFFECT_CATEGORY_FIELD.get(this) as StatusEffectType
    }

    private fun StatusEffect.getModifiers(): Map<EntityAttribute, EntityAttributeModifier> {
        return MOB_EFFECT_MODIFIERS_FIELD.get(this) as Map<EntityAttribute, EntityAttributeModifier>
    }

}
