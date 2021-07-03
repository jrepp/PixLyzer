package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.entity.decoration.painting.PaintingMotive
import net.minecraft.util.registry.Registry

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in MOTIVE_REGISTRY) {
            val resourceLocation = MOTIVE_REGISTRY.getId(motive)
            val motiveData = compound()
            motiveData["id"] = MOTIVE_REGISTRY.getRawId(motive)

            motiveData["width"] = motive.width
            motiveData["height"] = motive.height

            data[resourceLocation.toString()] = motiveData
        }
    }

    val MOTIVE_REGISTRY = getField(Registry::class.java, "PAINTING_MOTIVE", "MOTIVE")!!.get(null) as Registry<PaintingMotive>
}
