package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.registry.Registry

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in Registry.PAINTING_MOTIVE) {
            val resourceIdentifier = Registry.PAINTING_MOTIVE.getId(motive)
            val motiveData = JsonObject()
            motiveData.addProperty("id", Registry.PAINTING_MOTIVE.getRawId(motive))

            motiveData.addProperty("width", motive.width)
            motiveData.addProperty("height", motive.height)

            data.add(resourceIdentifier.toString(), motiveData)
        }
    }
}
