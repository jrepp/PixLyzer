package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.math.AxisAlignedBB

object VoxelShapeGenerator : Generator(
    "shapes"
) {
    private val AABBS: MutableList<AxisAlignedBB> = mutableListOf()

    override fun generate() {
        val shapes = JsonArray()
        //  for ((_, shape) in LegacyBlockGenerator.VOXEL_SHAPES) {
        //      shapes.add(shape.second.serialize())
        //  }
        data.add("shapes", shapes)


        val aabbs = JsonArray()
        for (aabb in AABBS) {
            aabbs.add(aabb.serialize())
        }
        data.add("aabbs", aabbs)
    }

    private fun AxisAlignedBB.serialize(): JsonObject {
        val json = JsonObject()

        val from = JsonArray()
        from.add(minX)
        from.add(minY)
        from.add(minZ)
        if (minX == minY && minY == minZ) {
            json.addProperty("from", minX)
        } else {
            json.add("from", from)
        }

        val to = JsonArray()
        to.add(maxX)
        to.add(maxY)
        to.add(maxZ)

        if (maxX == maxY && maxY == maxZ) {
            json.addProperty("to", maxX)
        } else {
            json.add("to", to)
        }

        return json
    }
}
