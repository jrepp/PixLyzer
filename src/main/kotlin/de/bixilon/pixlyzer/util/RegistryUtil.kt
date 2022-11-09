package de.bixilon.pixlyzer.util

import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.nullCast
import net.minecraft.util.registry.Registry

object RegistryUtil {
    private val REGISTRIES = ReflectionUtil.getClass("net.minecraft.util.registry.Registries")
    private val REGISTRY = ReflectionUtil.getClass("net.minecraft.util.registry.Registry")

    fun <T> getRegistry(vararg names: String): Registry<T>? {
        getField(REGISTRIES, *names)?.get(null)?.let { return it.nullCast() }

        return getField(REGISTRY, *names)?.get(null)?.nullCast()
    }
}
