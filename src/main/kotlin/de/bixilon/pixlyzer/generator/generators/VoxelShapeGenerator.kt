package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.math.Box
import net.minecraft.util.shape.VoxelShape

object VoxelShapeGenerator : Generator(
    "shapes"
) {
    private val AABBS: MutableList<Box> = mutableListOf()

    override fun generate() {
        val shapes = JsonArray()
        for ((_, shape) in BlockGenerator.VOXEL_SHAPES) {
            shapes.add(shape.second.serialize())
        }
        data.add("shapes", shapes)


        val aabbs = JsonArray()
        for (aabb in AABBS) {
            aabbs.add(aabb.serialize())
        }
        data.add("aabbs", aabbs)
    }


    private val VOXEL_SHAPE_FACES_FIELD = VoxelShape::class.java.getDeclaredField("shapeCache")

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
            val bounds = boundingBox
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

    private fun Box.serialize(): JsonObject {
        val json = JsonObject()

        val from = JsonArray()
        from.add(this.x1)
        from.add(this.y1)
        from.add(this.z1)
        if (x1 == y1 && y1 == z1) {
            json.addProperty("from", x1)
        } else {
            json.add("from", from)
        }

        val to = JsonArray()
        to.add(this.x2)
        to.add(this.y2)
        to.add(this.z2)

        if (x2 == y2 && y2 == z2) {
            json.addProperty("to", x2)
        } else {
            json.add("to", to)
        }

        return json
    }

}
