package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.block.Block
import net.minecraft.block.entity.BlockEntityType
import net.minecraft.util.registry.Registry

object BlockEntityGenerator : Generator(
    "block_entities"
) {
    override fun generate() {
        for (blockEntityType in Registry.BLOCK_ENTITY) {
            val resourceIdentifier = Registry.BLOCK_ENTITY.getId(blockEntityType)
            val blockEntityData = JsonObject()
            blockEntityData.addProperty("id", Registry.BLOCK_ENTITY.getRawId(blockEntityType))

            (BLOCK_ENTITY_VALID_BLOCKS_FIELD.get(blockEntityType) as Set<Block>).let {
                val blockTypes = JsonArray()

                for (block in it) {
                    blockTypes.add(Registry.BLOCK.getRawId(block))
                }

                if (blockTypes.size() > 0) {
                    blockEntityData.add("valid_blocks", blockTypes)
                }
            }

            data.add(resourceIdentifier.toString(), blockEntityData)
        }
    }

    private val BLOCK_ENTITY_VALID_BLOCKS_FIELD = BlockEntityType::class.java.getDeclaredField("blocks")

    init {
        BLOCK_ENTITY_VALID_BLOCKS_FIELD.isAccessible = true
    }
}
