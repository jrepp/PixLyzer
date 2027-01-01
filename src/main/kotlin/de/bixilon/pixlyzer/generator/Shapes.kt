package de.bixilon.pixlyzer.generator

import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.VoxelShape

/** Blocks share few shapes, and shapes share few boxes, so both are stored once and referred to by index. */
object Shapes {
    private val boxes: MutableMap<AABB, Int> = linkedMapOf()
    private val shapes: MutableMap<Any, Int> = linkedMapOf()

    fun id(shape: VoxelShape): Int {
        val indices = mutableListOf<Int>()
        shape.forAllBoxes { x1, y1, z1, x2, y2, z2 -> indices += boxes.getOrPut(AABB(x1, y1, z1, x2, y2, z2)) { boxes.size } }
        return shapes.getOrPut(indices.singleOrNull() ?: indices) { shapes.size }
    }

    private fun point(x: Double, y: Double, z: Double): Any = if (x == y && y == z) x else listOf(x, y, z)

    fun generate() = data(
        "shapes" to shapes.keys.toList(),
        "aabbs" to boxes.keys.map { mapOf("from" to point(it.minX, it.minY, it.minZ), "to" to point(it.maxX, it.maxY, it.maxZ)) },
    )
}
