package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.VoxelShape

object VoxelShapeGenerator : Generator(
    "shapes"
) {
    private val AABBS: MutableList<AABB> = mutableListOf()

    override fun generate() {
        val shapes = JsonArray()
        for ((_, shape) in BlockGenerator.VOXEL_SHAPES) {
            println("Shape ${shape.first}")
            shapes.add(shape.second.serialize())
        }
        data.add("shapes", shapes)


        val aabbs = JsonArray()
        for (aabb in AABBS) {
            aabbs.add(aabb.serialize())
        }
        data.add("aabbs", aabbs)
    }


    private val VOXEL_SHAPE_FACES_FIELD = VoxelShape::class.java.getDeclaredField("faces")

    init {
        VOXEL_SHAPE_FACES_FIELD.isAccessible = true
    }


    private fun VoxelShape.serialize(): JsonObject {
        val json = JsonObject()
        val faces = VOXEL_SHAPE_FACES_FIELD.get(this) as Array<VoxelShape>?
        if (faces != null) {
            check(faces.size == 6)

            val facesArray = JsonArray()
            for (face in faces) {
                if (face === this) {
                    facesArray.add(JsonObject())
                    continue
                }
                facesArray.add(face.serialize())
            }

            val firstFace = faces[0]
            var allTheSame = true
            for (face in faces) {
                if (face == firstFace) {
                    allTheSame = false
                    break
                }
            }
            if (allTheSame) {
                // remove all faces, except first one
                for (i in 1 until facesArray.size()) {
                    facesArray.remove(i)
                }
            }
            var allEmpty = true
            for (faceJson in facesArray) {
                if (faceJson.asJsonObject.size() > 0) {
                    allEmpty = false
                }
            }
            if (allEmpty) {
                json.add("faces", JsonArray())
            } else {
                json.add("faces", facesArray)
            }
        }
        if (!isEmpty) {
            val bounds = bounds()
            val boundsIndex = if (AABBS.contains(bounds)) {
                AABBS.indexOf(bounds)
            } else {
                val index = AABBS.size
                AABBS.add(bounds)
                index
            }
            json.addProperty("shape", boundsIndex)
        }
        return json
    }

    private fun AABB.serialize(): JsonObject {
        val json = JsonObject()

        val from = JsonArray()
        from.add(this.minX)
        from.add(this.minY)
        from.add(this.minZ)
        if (minX == minY && minY == minZ) {
            json.addProperty("from", minX)
        } else {
            json.add("from", from)
        }

        val to = JsonArray()
        to.add(this.maxX)
        to.add(this.maxY)
        to.add(this.maxZ)

        if (maxY == maxY && minY == maxY) {
            json.addProperty("to", maxY)
        } else {
            json.add("to", to)
        }

        return json
    }

}
