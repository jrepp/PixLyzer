package de.bixilon.pixlyzer.generator.generators.variants

import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.util.registry.Registry

object FrogVariantGenerator : VariantGenerator(
    "frog",
    getClass("net.minecraft.entity.passive.FrogVariant"),
    getField(Registry::class.java, "FROG_VARIANT")?.get(null) as Registry<Any>?,
)
