package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.generator.generators.models.ModelRegistry
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.block.Block
import java.util.*

object LegacyBlockGenerator : Generator(
    "legacy_blocks"
) {

    override fun generate() {
        for (block in Block.REGISTRY) {
            val resourceIdentifier = Block.REGISTRY.getNameForObject(block)
            val blockData = compound()
            blockData.put("id", Block.REGISTRY.getIDForObject(block))
            if (block.slipperiness != 0.6f) {
                blockData.put("friction", block.slipperiness)
            }
            blockData.put("explosion_resistance", block.blockResistance)
            if (block.lightValue != 0) {
                blockData.put("luminance", block.lightValue)
            }
            blockData.put("hardness", block.blockHardness)
            if (block.hasTileEntity) {
                blockData.put("has_block_entity", block.hasTileEntity)
            }
            blockData.put("material", MaterialGenerator.MATERIALS.inverse()[block.material].toString())



            blockData.put("default_state", block.getMetaFromState(block.defaultState))

            val states = compound()
            val statesArray = mutableListOf<Any>()
            for (meta in 0 until 16) {
                try {
                    val stateJson = compound()
                    val state = block.getStateFromMeta(meta)
                    val properties = compound()
                    for ((propertyName, propertyValue) in state.properties) {
                        properties.put(propertyName.name, propertyValue.toString().lowercase(Locale.getDefault()))
                    }
                    if (properties.isNotEmpty()) {
                        stateJson.put("properties", properties)
                    }

                    stateJson.put("luminance", state.lightValue)

                    stateJson.put("translation_key", "tile." + block.translationKey + ".name") // ToDo


                    try {
                        stateJson.put("render_state_file_name", ModelRegistry.getModelByBlockState(state))
                    } catch (exception: IllegalStateException) {
                        exception.printStackTrace()
                    }
                    if (statesArray.contains(stateJson)) {
                        continue
                    }
                    states.put(meta.toString(), stateJson)
                    statesArray.add(stateJson)
                } catch (exception: IllegalArgumentException) {
                    if (exception.message?.startsWith("Cannot set property") == true) {
                        continue
                    }
                    throw exception
                }
            }
            blockData.put("states", states)


            blockData.put("class", block::class.java.simpleName)

            data.put(resourceIdentifier.toString(), blockData)
        }
    }
}

