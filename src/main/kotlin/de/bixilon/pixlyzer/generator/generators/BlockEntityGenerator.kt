package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.addProperty
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.toInt
import net.minecraft.tileentity.TileEntity
import net.minecraft.util.ResourceLocation
import net.minecraft.util.registry.RegistryNamespaced

object BlockEntityGenerator : Generator(
    "block_entities"
) {
    override fun generate() {
        for ((blockEntityType, id, resourceIdentifier) in getBlockEntities()) {
            val blockEntityData = compound()
            blockEntityData.addProperty("id", id)
            if (blockEntityData["id"]?.toInt() == -1) {
                blockEntityData.remove("id")
            }


            data.put(resourceIdentifier.toString(), blockEntityData)
        }
    }


    private fun getBlockEntities(): MutableSet<Triple<Class<TileEntity>, Int, ResourceLocation>> {
        val registry = getField(TileEntity::class.java, "REGISTRY")!!.get(null) as RegistryNamespaced<ResourceLocation, Class<out TileEntity>>

        val field = RegistryNamespaced::class.java.getDeclaredField("inverseObjectRegistry")
        field.isAccessible = true
        val map = field.get(registry) as Map<*, *>
        val ret: MutableSet<Triple<Class<TileEntity>, Int, ResourceLocation>> = mutableSetOf()

        for ((clazz, resourceLocation) in map) {
            check(clazz is Class<*>)
            check(resourceLocation is ResourceLocation)
            ret.add(Triple(clazz as Class<TileEntity>, registry.getIDForObject(clazz), resourceLocation))
        }

        return ret
    }
}
