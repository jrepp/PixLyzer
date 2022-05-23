package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.registry.Registry

object ArgumentTypeGenerator : Generator(
    "argument_type",
    allowEmpty = true,
) {
    private val ARGUMENT_TYPE_REGISTRY = getField(Registry::class.java, "COMMAND_ARGUMENT_TYPE")?.get(null) as Registry<Any>?

    override fun generate() {
        for (type in ARGUMENT_TYPE_REGISTRY ?: return) {
            val data = compound()
            data["id"] = ARGUMENT_TYPE_REGISTRY.getRawId(type)
            this.data[ARGUMENT_TYPE_REGISTRY.getId(type).toString()] = data
        }
    }
}

