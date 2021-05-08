package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.util.math.Box
import net.minecraft.util.shape.VoxelShape

object VoxelShapeGenerator : Generator(
    "shapes"
) {
    private val AABBS: MutableMap<Box, Int> = mutableMapOf()

    override fun generate() {
        val shapes = JsonArray()
        val shapeList: MutableList<JsonElement> = mutableListOf()

        for ((voxelShape, id) in BlockGenerator.VOXEL_SHAPES) {
            shapeList.add(id, voxelShape)
        }
        for (voxelShape in shapeList) {
            shapes.add(voxelShape)
        }
        data.add("shapes", shapes)


        val aabbs = JsonArray()
        val aabbList: MutableList<Box> = mutableListOf()
        for ((aabb, index) in AABBS) {
            aabbList.add(index, aabb)
        }
        for (aabb in aabbList) {
            aabbs.add(aabb.serialize())
        }
        data.add("aabbs", aabbs)
    }


    fun VoxelShape.serialize(): JsonElement {
        val json = JsonArray()
        forEachBox { x1, y1, z1, x2, y2, z2 ->
            val aabb = Box(x1, y1, z1, x2, y2, z2)
            val index = AABBS.getOrPut(aabb) { AABBS.size }
            json.add(index)
        }
        if (json.size() == 1) {
            return json[0]
        }
        return json
    }

    private fun Box.serialize(): JsonObject {
        val minX = AABB_MIN_X_FIELD.getDouble(this)
        val minY = AABB_MIN_Y_FIELD.getDouble(this)
        val minZ = AABB_MIN_Z_FIELD.getDouble(this)

        val maxX = AABB_MAX_X_FIELD.getDouble(this)
        val maxY = AABB_MAX_Y_FIELD.getDouble(this)
        val maxZ = AABB_MAX_Z_FIELD.getDouble(this)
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

    private val AABB_MIN_X_FIELD = getField(Box::class.java, "minX", "x1")!!
    private val AABB_MIN_Y_FIELD = getField(Box::class.java, "minY", "y1")!!
    private val AABB_MIN_Z_FIELD = getField(Box::class.java, "minZ", "z1")!!

    private val AABB_MAX_X_FIELD = getField(Box::class.java, "maxX", "x2")!!
    private val AABB_MAX_Y_FIELD = getField(Box::class.java, "maxY", "y2")!!
    private val AABB_MAX_Z_FIELD = getField(Box::class.java, "maxZ", "z2")!!

}
