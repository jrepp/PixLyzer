package de.bixilon.pixlyzer.generator.generators

import com.google.common.collect.HashBiMap
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.material.Material
import java.lang.reflect.Modifier

object MaterialGenerator : Generator(
    "materials"
) {
    override fun generate() {
        for ((resourceLocation, material) in MATERIALS) {
            val materialData = JsonObject()
            materialData.addProperty("color", material.color.col)
            materialData.addProperty("push_reaction", material.pushReaction.name.toLowerCase())
            materialData.addProperty("blocks_motion", material.blocksMotion())
            materialData.addProperty("flammable", material.isFlammable)
            materialData.addProperty("liquid", material.isLiquid)
            materialData.addProperty("solid_blocking", material.isSolidBlocking)
            materialData.addProperty("replaceable", material.isReplaceable)
            materialData.addProperty("solid", material.isSolid)


            data.add(resourceLocation.toString(), materialData)
        }
    }

    private fun getMaterials(): HashBiMap<ResourceLocation, Material> {
        val materials: HashBiMap<ResourceLocation, Material> = HashBiMap.create()
        for (field in Material::class.java.declaredFields) {
            if (field.type != Material::class.java) {
                continue
            }
            if (!Modifier.isStatic(field.modifiers)) {
                continue
            }

            field.isAccessible = true
            materials[ResourceLocation(field.name.toLowerCase())] = field.get(null) as Material
        }

        return materials
    }


    val MATERIALS = getMaterials()
}
