package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType

object BlockEntityGenerator : Generator(
    "block_entities"
) {
    override fun generate() {
        for (blockEntityType in Registry.BLOCK_ENTITY_TYPE) {
            val resourceIdentifier = Registry.BLOCK_ENTITY_TYPE.getKey(blockEntityType)
            val blockEntityData = JsonObject()
            blockEntityData.addProperty("id", Registry.BLOCK_ENTITY_TYPE.getId(blockEntityType))

            (BLOCK_ENTITY_VALID_BLOCKS_FIELD.get(blockEntityType) as Set<Block>).let {
                val blockTypes = JsonArray()

                for (block in it) {
                    blockTypes.add(Registry.BLOCK.getId(block))
                }

                if (blockTypes.size() > 0) {
                    blockEntityData.add("valid_blocks", blockTypes)
                }
            }


            val blockEntity = blockEntityType.create()!!

            blockEntityData.addProperty("class", blockEntity::class.java.simpleName)

            data.add(resourceIdentifier.toString(), blockEntityData)
        }
    }

    private val BLOCK_ENTITY_VALID_BLOCKS_FIELD = BlockEntityType::class.java.getDeclaredField("validBlocks")

    init {
        BLOCK_ENTITY_VALID_BLOCKS_FIELD.isAccessible = true
    }
}
