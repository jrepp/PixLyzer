package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.entity.item.EntityPainting
import java.util.*

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in EntityPainting.EnumArt.values()) {
            val motiveData = compound()

            motiveData.put("name", motive.name.lowercase(Locale.getDefault()))


            motiveData.put("width", motive.sizeX)
            motiveData.put("height", motive.sizeY)

            motiveData.put("offset_x", motive.offsetX)
            motiveData.put("offset_y", motive.offsetY)

            data.put(motive.title, motiveData)
        }
    }
}
