package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonElement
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

                let {
                    val renderStateFileName = stateJson["render_state_file_name"]?.asString ?: return@let

                    val render = Util.readJsonMinecraftResource("assets/minecraft/blockstates/${renderStateFileName}.json")
                    stateJson.remove("render_state_file_name")

                    val multipartVariants: MutableMap<MutableMap<String, MutableSet<String>>, MutableList<JsonElement>> = mutableMapOf()


                    render["multipart"]?.asJsonArray?.let {
                        for (condition in it) {
                            check(condition is JsonObject)
                            val properties: MutableSet<MutableMap<String, MutableSet<String>>> = mutableSetOf()

                            fun addPropertyMap(json: JsonObject) {
                                val singlePropertyMap: MutableMap<String, MutableSet<String>> = mutableMapOf()
                                for ((property, propertyValue) in json.entrySet()) {
                                    val valueSet: MutableSet<String> = mutableSetOf()
                                    val propertyValues = propertyValue.asString.split("|")
                                    for (value in propertyValues) {
                                        valueSet.add(value)
                                    }
                                    singlePropertyMap[property.toLowerCase()] = valueSet
                                }
                                properties.add(singlePropertyMap)
                            }

                            condition["when"]?.asJsonObject?.let letWhen@{
                                it["OR"]?.asJsonArray?.let {
                                    for (or in it) {
                                        addPropertyMap(or.asJsonObject)
                                    }
                                    return@letWhen
                                }
                                addPropertyMap(it)
                            }
                            if (properties.isEmpty()) {
                                properties.add(mutableMapOf())
                            }
                            addBlockModel(condition["apply"])
                            for (propertyMap in properties) {
                                multipartVariants.getOrPut(propertyMap) { mutableListOf() }.add(condition["apply"])
                            }
                        }
                    }

                    val renderVariants: MutableMap<MutableMap<String, String>, JsonElement> = mutableMapOf()
                    render["variants"]?.asJsonObject?.entrySet()?.let {
                        for ((properties, variant) in it) {

                            addBlockModel(variant)
                            if (properties.isBlank()) {
                                renderVariants[mutableMapOf()] = variant
                                continue
                            }

                            val propertiesOut: MutableMap<String, String> = mutableMapOf()
                            for (split in properties.split(",")) {
                                if (split == "normal") {
                                    continue
                                }
                                val splitProperty = split.split("=")
                                propertiesOut[splitProperty[0].toLowerCase()] = splitProperty[1].toLowerCase()
                            }
                            renderVariants[propertiesOut] = variant
                        }
                    }


                    for ((propertyMap, variant) in renderVariants) {
                        var valid = true
                        for ((propertyName, propertyValue) in propertyMap) {
                            if ((stateJson["properties"]?.asJsonObject ?: JsonObject())[propertyName]?.asString != propertyValue) {
                                valid = false
                                break
                            }
                        }
                        if (valid) {
                            stateJson.add("render", variant)
                        }
                    }
                    val multipart = JsonArray()
                    for ((properties, elementList) in multipartVariants) {
                        var valid = true
                        for ((propertyName, values) in properties) {
                            if (!(stateJson["properties"]?.asJsonObject ?: JsonObject()).has(propertyName)) {
                                valid = false
                                break
                            }
                            if (!values.contains((stateJson["properties"]?.asJsonObject ?: JsonObject())[propertyName].asString)) {
                                valid = false
                                break
                            }
                        }
                        if (valid) {
                            for (element in elementList) {
                                if (element is JsonArray) {
                                    for (apply in element) {
                                        if (!multipart.contains(apply)) {
                                            multipart.add(apply)
                                        }
                                    }
                                } else if (element is JsonObject) {
                                    if (!multipart.contains(element)) {
                                        multipart.add(element)
                                    }
                                }
                            }
                        }
                    }

                    if (multipart.size() > 0 && !stateJson.has("render")) {
                        val multipartWrapper = JsonArray()
                        multipartWrapper.add(multipart)
                        stateJson.add("render", multipartWrapper)
                    }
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

    private fun addBlockModel(json: JsonElement) {
        when (json) {
            is JsonObject -> {
                json.addProperty("model", "minecraft:block/" + json["model"].asString)
                ModelsGenerator.MODELS_TO_GENERATE.add(json["model"].asString)
            }
            is JsonArray -> {
                for (element in json) {
                    check(element is JsonObject)
                    element.addProperty("model", "minecraft:block/" + element["model"].asString)
                    ModelsGenerator.MODELS_TO_GENERATE.add(element["model"].asString)
                }
            }
            else -> {
                error("Invalid variant json")
            }
        }
    }

}
