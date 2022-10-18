package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import de.bixilon.pixlyzer.util.Util.JSON_MAP_TYPE
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.text.Decoration
import net.minecraft.text.Decoration.Parameter
import net.minecraft.util.registry.BuiltinRegistries

object MessageTypeGenerator : Generator(
    "message_types"
) {

    override fun generate() {
        val registry = BuiltinRegistries.MESSAGE_TYPE
        for (type in registry) {
            val identifier = registry.getId(type)

            val json = compound()

            json["id"] = registry.getRawId(type)
            json["chat"] = type.chat.serialize()
            json["narration"] = type.narration.serialize()

            this.data[identifier.toString()] = json
        }
    }

    fun Decoration.serialize(): Map<String, Any> {
        return mapOf(
            "translation_key" to translationKey,
            "parameters" to parameters.serialize(),
            "style" to Util.MAPPER.convertValue(style, JSON_MAP_TYPE),
        )
    }

    fun Collection<Parameter>.serialize(): List<Any> {
        val output: MutableList<Any> = mutableListOf()

        for (entry in this) {
            output += entry.name.lowercase()
        }

        return output
    }
}
