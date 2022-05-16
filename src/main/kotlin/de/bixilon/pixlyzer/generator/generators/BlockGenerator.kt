package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import de.bixilon.pixlyzer.util.Util.asCompound
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.toCompound
import de.bixilon.pixlyzer.util.Util.toInt

object BlockGenerator : Generator(
    "blocks"
) {
    private val FLATTENING_DATA_FIXER = Util.readJsonResource("block_data_fixer.min.json")

    override fun generate() {
        for ((resourceLocation, blockJson) in LegacyBlockGenerator.data) {
            check(blockJson is Map<*, *>)

            val blockId = blockJson["id"].toInt()
            for ((meta, state) in blockJson["states"].asCompound()) {
                val meta = meta.toInt()
                check(state is Map<*, *>)
                val combinedId = blockId shl 4 or meta

                val flatteningData = FLATTENING_DATA_FIXER[combinedId.toString()].asCompound()

                val newBlockJson = compound()
                newBlockJson.put("id", blockId)
                blockJson["explosion_resistance"]?.let { newBlockJson.put("explosion_resistance", it) }
                blockJson["hardness"]?.let { newBlockJson.put("hardness", it) }
                blockJson["class"]?.let { newBlockJson.put("class", it) }
                newBlockJson.put("item", combinedId)
                newBlockJson.put("default_state", combinedId)


                val stateJson = compound()

                stateJson["original_resource_location"] = resourceLocation
                stateJson["original_id"] = blockId
                stateJson["original_meta"] = meta
                blockJson["material"]?.let { stateJson["material"] = it }




                for ((originalStateKey, originalStateValue) in state) {
                    if (originalStateKey == "properties") {
                        continue
                    }
                    if (originalStateKey == null || originalStateValue == null) {
                        continue
                    }
                    stateJson.put(originalStateKey, originalStateValue)
                }

                flatteningData["properties"]?.asCompound()?.let {
                    stateJson.put("properties", it)
                }

                data[flatteningData["resource_location"].toString()]?.toCompound()?.let {
                    it["states"].asCompound().put(combinedId.toString(), stateJson)
                } ?: let {
                    val statesJson = compound()
                    statesJson.put(combinedId.toString(), stateJson)
                    newBlockJson.put("states", statesJson)
                    data.put(flatteningData["resource_location"].toString(), newBlockJson)
                }
            }
        }
    }
}
