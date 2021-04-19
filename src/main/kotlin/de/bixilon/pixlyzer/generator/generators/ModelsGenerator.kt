package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import net.minecraft.util.ResourceLocation

object ModelsGenerator : Generator(
    "models"
) {
    val MODELS_TO_GENERATE: MutableList<String> = mutableListOf()
    override fun generate() {
        for (model in MODELS_TO_GENERATE) {
            val resourceLocation = ResourceLocation(model)
            loadModel(resourceLocation)
        }
        //  for (item in Item.REGISTRY) {
        //      val itemIdentifier = Item.REGISTRY.getNameForObject(item)!!
        //      loadModel(ResourceLocation(itemIdentifier.namespace, "item/" + itemIdentifier.path))
        //  }
    }

    private fun loadModel(resourceLocation: ResourceLocation) {
        if (data.has(resourceLocation.toString())) {
            return
        }
        if (resourceLocation == ResourceLocation("minecraft:item/air")) {
            return
        }
        data.add(resourceLocation.toString(), Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json"))

        val modelJson = Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json")
        modelJson["parent"]?.let {
            if (!it.asString.startsWith("builtin/")) {
                loadModel(ResourceLocation(it.asString))
            }
        }
        modelJson["overrides"]?.asJsonArray?.let {
            for (override in it) {
                override.asJsonObject["model"]?.let {
                    loadModel(ResourceLocation(it.asString))
                }
            }
        }
    }

}
