package de.bixilon.pixlyzer.generator.generators.variants

import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.util.registry.Registry

object CatVariantGenerator : VariantGenerator(
    "cat",
    getClass("net.minecraft.entity.passive.CatVariant"),
    getField(Registry::class.java, "CAT_VARIANT")?.get(null) as Registry<Any>?,
)
