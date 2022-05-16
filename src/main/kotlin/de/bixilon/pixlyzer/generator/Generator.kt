package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.PixLyzer
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.nullCast
import net.minecraft.util.ResourceLocation

abstract class Generator(
    val name: String,
    val allowedFail: Boolean = false,
    val allowEmpty: Boolean = false,
) {
    val resourceLocationFixes = PixLyzer.IDENTIFIER_FIXES[name]?.nullCast() ?: mutableMapOf<String, Any>()

    val entries
        get() = data.size

    val data = compound()

    abstract fun generate()

    open fun test() {}

    open fun fixResourceLocation(resourceLocation: ResourceLocation): ResourceLocation {
        resourceLocationFixes[resourceLocation.toString()]?.toString()?.let {
            return ResourceLocation(it)
        }
        resourceLocationFixes[resourceLocation.path]?.toString()?.let {
            return ResourceLocation(it)
        }
        return resourceLocation
    }
}
