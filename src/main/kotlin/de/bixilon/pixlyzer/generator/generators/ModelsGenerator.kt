package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
import de.bixilon.pixlyzer.util.Util.listCast
import de.bixilon.pixlyzer.util.Util.mapCast
import net.minecraft.util.Identifier
import net.minecraft.util.registry.Registry

object ModelsGenerator : Generator(
    "models"
) {
    val MODELS_TO_GENERATE: MutableList<String> = mutableListOf()
    override fun generate() {
        for (model in MODELS_TO_GENERATE) {
            val resourceLocation = Identifier(model)
            loadModel(resourceLocation)
        }
        for (item in Registry.ITEM) {
            val itemIdentifier = Registry.ITEM.getId(item)
            loadModel(Identifier(itemIdentifier.namespace, "item/" + itemIdentifier.path))
        }
    }

    private fun loadModel(resourceLocation: Identifier) {
        if (data.containsKey(resourceLocation.toString())) {
            return
        }
        data[resourceLocation.toString()] = Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json")

        val modelJson = Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json")
        modelJson["parent"]?.let {
            if (!it.toString().startsWith("builtin/")) {
                loadModel(Identifier(it as String))
            }
        }
        modelJson["overrides"]?.listCast<Any>()?.let {
            for (override in it) {
                override.mapCast()!!["model"]?.let {
                    loadModel(Identifier(it as String))
                }
            }
        }
    }

}
