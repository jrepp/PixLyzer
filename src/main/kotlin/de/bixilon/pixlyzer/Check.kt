package de.bixilon.pixlyzer

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import java.io.File
import kotlin.system.exitProcess

/** Compares generated ids, states and item properties with the reports of Minecraft's own data generator (1.21 and newer). */
object Check {
    private val MAPPER = ObjectMapper()
    private val REGISTRIES = mapOf(
        "argument_type" to "command_argument_type", "sound_events" to "sound_event", "container_types" to "menu", "particles" to "particle_type",
        "statistics" to "stat_type", "villager_types" to "villager_type", "villager_professions" to "villager_profession",
        "points_of_interest" to "point_of_interest_type", "block_entities" to "block_entity_type", "status_effects" to "mob_effect",
        "potions" to "potion", "fluids" to "fluid", "items" to "item", "blocks" to "block", "entities" to "entity_type",
        "variant/cat" to "cat_variant", "variant/frog" to "frog_variant",
    )
    private val errors = mutableListOf<String>()
    private var checked = 0

    private fun expect(where: String, expected: Any?, actual: Any?) {
        checked++
        if (expected != actual) errors += "$where: expected $expected, got $actual"
    }

    private fun JsonNode.text() = asText().lowercase()

    @JvmStatic
    fun main(args: Array<String>) {
        val (store, version, reports) = args
        val output = File(store, "json/$version")
        fun data(name: String) = MAPPER.readTree(output.resolve("$name.json"))

        val registries = MAPPER.readTree(File(reports, "registries.json"))
        for ((name, registry) in REGISTRIES) {
            // Entities also contain the abstract classes, which have no id.
            val actual = data(name).properties().filter { it.value.has("id") }.associate { it.key to it.value["id"].asInt() }
            val expected = registries["minecraft:$registry"]["entries"].properties().associate { it.key to it.value["protocol_id"].asInt() }
            for (key in expected.keys + actual.keys) expect("$name/$key/id", expected[key], actual[key])
        }

        val blocks = data("blocks")
        for ((name, block) in MAPPER.readTree(File(reports, "blocks.json")).properties()) {
            val states = blocks[name]?.get("states") ?: continue // already reported above
            expect("$name/states", block["states"].size(), states.size())
            for (state in block["states"]) {
                val id = state["id"].asText()
                fun JsonNode?.stateProperties() = this?.get("properties")?.properties()?.associate { it.key to it.value.text() } ?: emptyMap()
                expect("$name/$id", state.stateProperties(), states[id].stateProperties())
                if (state.path("default").asBoolean()) expect("$name/default_state", id, blocks[name]["default_state"].asText())
            }
        }

        val rarities = data("rarities").map { it["name"].asText() }
        val items = data("items")
        for ((name, item) in MAPPER.readTree(File(reports, "items.json")).properties()) {
            val components = item["components"]
            val actual = items[name] ?: continue
            expect("$name/max_stack_size", components["minecraft:max_stack_size"].asInt(), actual["max_stack_size"]?.asInt() ?: 64)
            expect("$name/max_damage", components["minecraft:max_damage"]?.asInt(), actual["max_damage"]?.asInt())
            expect("$name/rarity", components["minecraft:rarity"].asText(), rarities[actual["rarity"]?.asInt() ?: 0])
            expect("$name/nutrition", components["minecraft:food"]?.get("nutrition")?.asInt(), actual["food_properties"]?.get("nutrition")?.asInt())
        }

        errors.take(40).forEach(::println)
        println("$checked values checked, ${errors.size} differ")
        exitProcess(if (errors.isEmpty()) 0 else 1)
    }
}
