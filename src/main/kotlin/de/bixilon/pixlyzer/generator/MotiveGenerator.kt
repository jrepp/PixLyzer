package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject
import net.minecraft.core.Registry

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in Registry.MOTIVE) {
            val resourceIdentifier = Registry.MOTIVE.getKey(motive)
            val motiveData = JsonObject()
            motiveData.addProperty("id", Registry.MOTIVE.getId(motive))

            motiveData.addProperty("width", motive.width)
            motiveData.addProperty("height", motive.height)

            data.add(resourceIdentifier.toString(), motiveData)
        }
    }
}
