package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util
import de.bixilon.pixlyzer.util.Util.JSON_MAP_TYPE
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.mapCast
import de.bixilon.pixlyzer.util.Util.nullCast
import net.minecraft.text.Decoration
import net.minecraft.text.Decoration.Parameter
import net.minecraft.text.Style
import net.minecraft.util.registry.Registry
import java.util.*

object MessageTypeGenerator : Generator(
    "message_types",
    allowedFail = true,
    allowEmpty = true,
) {
    private val DEFAULT_FONT = Util.MAPPER.convertValue<MutableMap<String, Any>>(Style.DEFAULT_FONT_ID, JSON_MAP_TYPE)


    val registry = getField(getClass("net.minecraft.util.registry.BuiltinRegistries"), "MESSAGE_TYPE")?.get(null) as Registry<Any>?
    val messageTypeClass = getClass("net.minecraft.network.message.MessageType")

    override fun generate() {
        if (registry == null) {
            return
        }

        for (type in registry) {
            val identifier = registry.getId(type)

            val json = compound()

            json["id"] = registry.getRawId(type)
            getField(messageTypeClass, "chat")?.get(type)?.serializeChat()?.let { json["chat"] = it }
            getField(messageTypeClass, "narration")?.get(type)?.nullCast<Decoration>()?.serialize()?.let { json["narration"] = it }

            this.data[identifier.toString()] = json
        }
    }

    private fun Any.serializeChat(): Map<String, Any?>? {
        if (this is Decoration) {
            return this.serialize()
        }
        return getField(this::class.java, "decoration")?.nullCast<Optional<Decoration>>()?.get()?.serialize()
    }

    fun Decoration.serialize(): Map<String, Any?> {
        return mapOf(
            "translation_key" to translationKey,
            "parameters" to parameters.serialize(),
            "style" to Util.MAPPER.convertValue<MutableMap<String, Any>>(style, JSON_MAP_TYPE).trimStyle(),
        )
    }

    fun Collection<Parameter>.serialize(): List<Any> {
        val output: MutableList<Any> = mutableListOf()

        for (entry in this) {
            output += entry.name.lowercase()
        }

        return output
    }

    fun MutableMap<String, Any>.trimStyle(): Map<String, Any>? {
        if (this["empty"] == true) {
            return null
        }
        remove("empty")
        removeIf("underlined") { it == false }
        removeIf("strikethrough") { it == false }
        removeIf("bold") { it == false }
        removeIf("italic") { it == false }
        removeIf("obfuscated") { it == false }
        removeIf("font") { it == DEFAULT_FONT }

        this.remove("color")?.mapCast()?.let { color ->
            val name = color["name"]
            if (name != null) {
                this["color"] = name
                return@let
            }
            this["color"] = color["hexCode"]!!
        }

        return this
    }

    fun <K, V> MutableMap<K, V>.removeIf(key: K, check: (V?) -> Boolean) {
        if (check(this[key])) {
            remove(key)
        }
    }
}
