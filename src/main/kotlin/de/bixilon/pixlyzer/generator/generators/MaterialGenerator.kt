package de.bixilon.pixlyzer.generator.generators

import com.google.common.collect.HashBiMap
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.block.material.Material
import net.minecraft.util.ResourceLocation
import java.lang.reflect.Modifier
import java.util.*

object MaterialGenerator : Generator(
    "materials"
) {
    override fun generate() {
        for ((resourceLocation, material) in MATERIALS) {
            val materialData = compound()
            materialData.put("color", material.materialMapColor.colorValue)
            materialData.put("push_reaction", material.pushReaction.name.lowercase(Locale.getDefault()))
            materialData.put("blocks_motion", material.blocksMovement())
            materialData.put("flammable", material.canBurn)
            materialData.put("liquid", material.isLiquid)
            materialData.put("solid_blocking", material.blocksLight())
            materialData.put("replaceable", material.isReplaceable)
            materialData.put("solid", material.isSolid)


            data.put(resourceLocation.toString(), materialData)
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
            materials[ResourceLocation(field.name.lowercase(Locale.getDefault()))] = field.get(null) as Material
        }

        return materials
    }


    val MATERIALS = getMaterials()
}
