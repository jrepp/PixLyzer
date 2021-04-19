package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.PixLyzer
import net.minecraft.util.ResourceLocation

abstract class Generator(
    val name: String,
    val allowedFail: Boolean = false,
    val allowEmpty: Boolean = false,
) {
    val resourceLocationFixes = PixLyzer.IDENTIFIER_FIXES[name]?.asJsonObject ?: JsonObject()

    val entries
        get() = data.size()

    val data = JsonObject()

    abstract fun generate()

    open fun test() {}

    open fun fixResourceLocation(resourceLocation: ResourceLocation): ResourceLocation {
        resourceLocationFixes[resourceLocation.toString()]?.asString?.let {
            return ResourceLocation(it)
        }
        resourceLocationFixes[resourceLocation.path]?.asString?.let {
            return ResourceLocation(it)
        }
        return resourceLocation
    }
}
