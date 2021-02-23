package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import net.minecraft.resources.ResourceLocation

object ModelsGenerator : Generator(
    "models"
) {
    val MODELS_TO_GENERATE: MutableList<String> = mutableListOf()
    override fun generate() {
        for (model in MODELS_TO_GENERATE) {
            val resourceLocation = ResourceLocation(model)
            loadModel(resourceLocation)
        }
    }

    private fun loadModel(resourceLocation: ResourceLocation) {
        val modelJson = Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json")
        modelJson["parent"]?.let {
            loadModel(ResourceLocation(it.asString))
        }
        data.add(resourceLocation.toString(), Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json"))

    }

}
