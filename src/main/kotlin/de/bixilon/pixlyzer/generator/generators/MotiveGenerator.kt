package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.entity.item.EntityPainting

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in EntityPainting.EnumArt.values()) {
            val motiveData = JsonObject()

            motiveData.addProperty("name", motive.name.toLowerCase())


            motiveData.addProperty("width", motive.sizeX)
            motiveData.addProperty("height", motive.sizeY)

            motiveData.addProperty("offset_x", motive.offsetX)
            motiveData.addProperty("offset_y", motive.offsetY)

            data.add(motive.title, motiveData)
        }
    }
}
