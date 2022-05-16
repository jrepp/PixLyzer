package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.math.AxisAlignedBB

object VoxelShapeGenerator : Generator(
    "shapes"
) {
    private val AABBS: MutableList<AxisAlignedBB> = mutableListOf()

    override fun generate() {
        val shapes = mutableListOf<Any>()
        //  for ((_, shape) in LegacyBlockGenerator.VOXEL_SHAPES) {
        //      shapes.add(shape.second.serialize())
        //  }
        data.put("shapes", shapes)


        val aabbs = mutableListOf<Any>()
        for (aabb in AABBS) {
            aabbs.add(aabb.serialize())
        }
        data.put("aabbs", aabbs)
    }

    private fun AxisAlignedBB.serialize(): MutableMap<Any, Any> {
        val json = compound()

        val from = mutableListOf<Any>()
        from.add(minX)
        from.add(minY)
        from.add(minZ)
        if (minX == minY && minY == minZ) {
            json.put("from", minX)
        } else {
            json.put("from", from)
        }

        val to = mutableListOf<Any>()
        to.add(maxX)
        to.add(maxY)
        to.add(maxZ)

        if (maxX == maxY && maxY == maxZ) {
            json.put("to", maxX)
        } else {
            json.put("to", to)
        }

        return json
    }
}
