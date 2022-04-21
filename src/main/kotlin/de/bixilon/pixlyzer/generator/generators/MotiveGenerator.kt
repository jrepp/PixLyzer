package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.registry.Registry

object MotiveGenerator : Generator(
    "motives"
) {
    override fun generate() {
        for (motive in MOTIVE_REGISTRY) {
            val resourceLocation = MOTIVE_REGISTRY.getId(motive)
            val motiveData = compound()
            motiveData["id"] = MOTIVE_REGISTRY.getRawId(motive)

            motiveData["width"] = WIDTH_FIELD.get(motive) as Int
            motiveData["height"] = HEIGHT_FIELD.get(motive) as Int

            data[resourceLocation.toString()] = motiveData
        }
    }

    val MOTIVE_REGISTRY = getField(Registry::class.java, "PAINTING_VARIANT", "PAINTING_MOTIVE", "MOTIVE")!!.get(null) as Registry<Any>
    val MOTIVE_CLASS = getClass("net.minecraft.entity.decoration.painting.PaintingVariant", "net.minecraft.entity.decoration.painting.PaintingMotive")
    val WIDTH_FIELD = getField(MOTIVE_CLASS, "width")!!
    val HEIGHT_FIELD = getField(MOTIVE_CLASS, "height")!!
}
