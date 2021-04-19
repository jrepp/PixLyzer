package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.generator.generators.models.ModelRegistry
import net.minecraft.block.Block

object LegacyBlockGenerator : Generator(
    "legacy_blocks"
) {
    // val VOXEL_SHAPES: MutableMap<String, Pair<Int, VoxelShape>> = mutableMapOf()

    override fun generate() {

        for (block in Block.REGISTRY) {
            val resourceIdentifier = Block.REGISTRY.getNameForObject(block)
            val blockData = JsonObject()
            blockData.addProperty("id", Block.REGISTRY.getIDForObject(block))
            if (block.slipperiness != 0.6f) {
                blockData.addProperty("friction", block.slipperiness)
            }
            blockData.addProperty("explosion_resistance", block.blockResistance)
            if (block.lightValue != 0) {
                blockData.addProperty("luminance", block.lightValue)
            }
            blockData.addProperty("hardness", block.blockHardness)
            if (block.hasTileEntity) {
                blockData.addProperty("has_block_entity", block.hasTileEntity)
            }
            blockData.addProperty("material", MaterialGenerator.MATERIALS.inverse()[block.material].toString())



            blockData.addProperty("default_state", block.getMetaFromState(block.defaultState))

            val states = JsonObject()
            val statesArray = JsonArray()
            for (meta in 0 until 16) {
                try {
                    val stateJson = JsonObject()
                    val state = block.getStateFromMeta(meta)
                    val properties = JsonObject()
                    for ((propertyName, propertyValue) in state.properties) {
                        properties.addProperty(propertyName.name, propertyValue.toString().toLowerCase())
                    }
                    if (properties.size() > 0) {
                        stateJson.add("properties", properties)
                    }

                    stateJson.addProperty("luminance", state.lightValue)

                    stateJson.addProperty("translation_key", "tile." + block.translationKey + ".name") // ToDo


                    try {
                        stateJson.addProperty("render_state_file_name", ModelRegistry.getModelByBlockState(state))
                    } catch (exception: IllegalStateException) {
                        exception.printStackTrace()
                    }
                    if (statesArray.contains(stateJson)) {
                        continue
                    }
                    states.add(meta.toString(), stateJson)
                    statesArray.add(stateJson)
                } catch (exception: IllegalArgumentException) {
                    if (exception.message?.startsWith("Cannot set property") == true) {
                        continue
                    }
                    throw exception
                }
            }
            blockData.add("states", states)


            blockData.addProperty("class", block::class.java.simpleName)

            data.add(resourceIdentifier.toString(), blockData)
        }
    }
}

