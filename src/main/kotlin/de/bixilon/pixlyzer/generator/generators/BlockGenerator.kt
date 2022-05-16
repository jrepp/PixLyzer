package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util

object BlockGenerator : Generator(
    "blocks"
) {
    private val FLATTENING_DATA_FIXER = Util.readJsonResource("block_data_fixer.min.json")

    override fun generate() {
        for ((resourceLocation, blockJson) in LegacyBlockGenerator.data.entrySet()) {
            check(blockJson is JsonObject)

            val blockId = blockJson["id"].asInt
            for ((meta, state) in blockJson["states"].asJsonObject.entrySet()) {
                val meta = meta.toInt()
                check(state is JsonObject)
                val combinedId = blockId shl 4 or meta

                val flatteningData = FLATTENING_DATA_FIXER[combinedId.toString()].asJsonObject

                val newBlockJson = JsonObject()
                newBlockJson.addProperty("id", blockId)
                newBlockJson.add("explosion_resistance", blockJson["explosion_resistance"])
                newBlockJson.add("hardness", blockJson["hardness"])
                newBlockJson.add("class", blockJson["class"])
                newBlockJson.addProperty("item", combinedId)
                newBlockJson.addProperty("default_state", combinedId)


                val stateJson = JsonObject()

                stateJson.addProperty("original_resource_location", resourceLocation)
                stateJson.addProperty("original_id", blockId)
                stateJson.addProperty("original_meta", meta)
                stateJson.add("material", blockJson["material"])




                for ((originalStateKey, originalStateValue) in state.entrySet()) {
                    if (originalStateKey == "properties") {
                        continue
                    }
                    stateJson.add(originalStateKey, originalStateValue)
                }

                flatteningData["properties"]?.asJsonObject?.let {
                    stateJson.add("properties", it)
                }

                data[flatteningData["resource_location"].asString]?.asJsonObject?.let {
                    it["states"].asJsonObject.add(combinedId.toString(), stateJson)
                } ?: let {
                    val statesJson = JsonObject()
                    statesJson.add(combinedId.toString(), stateJson)
                    newBlockJson.add("states", statesJson)
                    data.add(flatteningData["resource_location"].asString, newBlockJson)
                }
            }
        }
    }
}
