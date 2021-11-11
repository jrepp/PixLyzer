package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.entity.attribute.EntityAttribute
import net.minecraft.entity.attribute.EntityAttributeModifier
import net.minecraft.entity.effect.StatusEffect
import net.minecraft.util.registry.Registry
import java.lang.reflect.Field

object StatusEffectGenerator : Generator(
    "status_effects"
) {
    override fun generate() {
        for (mobEffect in STATUS_EFFECT_REGISTRY) {
            val resourceLocation = STATUS_EFFECT_REGISTRY.getId(mobEffect)
            val mobEffectData = compound()
            mobEffectData["id"] = STATUS_EFFECT_REGISTRY.getRawId(mobEffect)

            // ToDO: Was renamed from name to category mobEffectData["category"] = mobEffect.type.name.toLowerCase() // ToDo: add category color
            mobEffectData["color"] = mobEffect.color

            mobEffect.getTranslationKey()?.let {
                mobEffectData["translation_key"] = it
            }
            val modifiers = compound()

            for ((attribute, modifier) in mobEffect.getModifiers()) {
                val modifierData = compound()
                modifierData["name"] = modifier.name.toLowerCase()
                modifierData["uuid"] = modifier.id.toString()
                modifierData["amount"] = AMOUNT_ENTITY_ATTRIBUTE_MODIFIER_FIELD.getDouble(modifier)
                modifierData["operation"] = modifier.operation.name.toLowerCase()

                modifiers[EntityGenerator.getKeyFromMobEffect(attribute)] = modifierData
            }

            if (modifiers.isNotEmpty()) {
                mobEffectData["attributes"] = modifiers
            }

            data[resourceLocation.toString()] = mobEffectData
        }
    }

    //     private val MOB_EFFECT_CATEGORY_FIELD: Field = StatusEffect::class.java.getDeclaredField("type")
    private val MOB_EFFECT_MODIFIERS_FIELD: Field = StatusEffect::class.java.getDeclaredField("attributeModifiers")
    private val AMOUNT_ENTITY_ATTRIBUTE_MODIFIER_FIELD = getField(EntityAttributeModifier::class.java, "amount", "value")!!

    init {
        // MOB_EFFECT_CATEGORY_FIELD.isAccessible = true
        MOB_EFFECT_MODIFIERS_FIELD.isAccessible = true
    }

    // private fun StatusEffect.getCategory(): StatusEffectType {
    //     return MOB_EFFECT_CATEGORY_FIELD.get(this) as StatusEffectType
    // }

    private fun StatusEffect.getModifiers(): Map<EntityAttribute, EntityAttributeModifier> {
        return MOB_EFFECT_MODIFIERS_FIELD.get(this) as Map<EntityAttribute, EntityAttributeModifier>
    }

    val STATUS_EFFECT_REGISTRY = getField(Registry::class.java, "STATUS_EFFECT", "MOB_EFFECT")!!.get(null) as Registry<StatusEffect>
}
