package de.bixilon.pixlyzer

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper

/**
 * PixLyzer used to run on Yarn names, and the class names in its data are part of the format: Minosoft selects its
 * block, item and entity types by them. This table keeps them. A class that is not listed keeps its Mojang name.
 */
object Names {
    private val table: JsonNode = Names::class.java.getResourceAsStream("/names.json").use(ObjectMapper()::readTree)
    private val classes = table["classes"]
    private val entityData = table["entity_data"]
    val missing: MutableSet<String> = sortedSetOf()

    fun of(type: Class<*>): String {
        val name = type.name.removePrefix(type.packageName).removePrefix(".")
        return classes[name]?.asText() ?: name
    }

    fun entityData(type: Class<*>, field: String): String {
        val name = "${type.simpleName}.$field"
        return entityData[name]?.asText() ?: name.also { missing += it }
    }
}
