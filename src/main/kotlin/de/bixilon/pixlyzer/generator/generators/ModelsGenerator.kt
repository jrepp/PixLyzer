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

            data.add(resourceLocation.toString(), Util.readJsonMinecraftResource("assets/${resourceLocation.namespace}/models/${resourceLocation.path}.json"))
        }
    }

}
