package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.client.color.block.BlockColors
import net.minecraft.core.IdMapper
import net.minecraft.core.Registry
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateHolder

object BlockGenerator : Generator(
    "blocks"
) {
    override fun generate() {
        val stateMap: MutableMap<Block, MutableSet<BlockState>> = mutableMapOf()

        for (state in BLOCK_STATE_REGISTRY) {
            val owner = BLOCK_STATE_OWNER_FIELD.get(state) as Block
            val blockSet = stateMap[owner] ?: mutableSetOf()
            if (blockSet.isEmpty()) {
                stateMap[owner] = blockSet
            }
            blockSet.add(state)
        }


        for (block in Registry.BLOCK) {
            val resourceIdentifier = Registry.BLOCK.getKey(block)
            val blockData = JsonObject()
            blockData.addProperty("id", Registry.BLOCK.getId(block))
            blockData.addProperty("explosion_resistance", block.explosionResistance)
            blockData.addProperty("item", Registry.ITEM.getId(block.asItem()))
            if (block.friction != 0.6f) {
                blockData.addProperty("friction", block.friction)
            }
            if (block.speedFactor != 1.0f) {
                blockData.addProperty("speed_factor", block.speedFactor)
            }
            if (block.jumpFactor != 1.0f) {
                blockData.addProperty("jump_factor", block.jumpFactor)
            }
            blockData.addProperty("default_state", Block.getId(block.defaultBlockState()))
            blockData.addProperty("has_collision", BLOCK_HAS_COLLISION_FIELD.getBoolean(block))
            blockData.addProperty("has_dynamic_shape", block.hasDynamicShape())

            val states = JsonObject()

            val colorProperties = DEFAULT_BLOCK_COLORS.getColoringProperties(block)

            // tints
            when (block) {
                Blocks.LARGE_FERN, Blocks.TALL_GRASS -> {
                    blockData.addProperty("tint", "minecraft:shearing_double_plant_tint")
                }
                Blocks.GRASS_BLOCK, Blocks.FERN, Blocks.GRASS, Blocks.POTTED_FERN -> {
                    blockData.addProperty("tint", "minecraft:grass_tint")
                }
                Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES, Blocks.ATTACHED_MELON_STEM, Blocks.ATTACHED_PUMPKIN_STEM -> {
                    blockData.addProperty("tint_color", DEFAULT_BLOCK_COLORS.getColor(block.defaultBlockState(), null, null))
                }
                Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE -> {
                    blockData.addProperty("tint", "minecraft:foliage_tint")
                }
                Blocks.WATER, Blocks.BUBBLE_COLUMN, Blocks.CAULDRON -> {
                    blockData.addProperty("tint", "minecraft:water_tint")
                }
                Blocks.SUGAR_CANE -> {
                    blockData.addProperty("tint", "minecraft:sugar_cane_tint")
                }
                Blocks.LILY_PAD -> {
                    blockData.addProperty("tint", "minecraft:lily_pad_tint")
                }
            }


            for (state in stateMap[block]!!) {
                val stateData = JsonObject()

                if (state.lightEmission != 0) {
                    stateData.addProperty("light_emission", state.lightEmission)
                }
                if (state.isRandomlyTicking) {
                    stateData.addProperty("is_randomly_ticking", state.isRandomlyTicking)
                }
                if (state.useShapeForLightOcclusion()) {
                    stateData.addProperty("use_shape_for_light_occlusion", state.useShapeForLightOcclusion())
                }
                if (state.soundType.volume != 1f) {
                    stateData.addProperty("sound_type_volume", state.soundType.volume)
                }
                if (state.soundType.pitch != 1f) {
                    stateData.addProperty("sound_type_volume", state.soundType.pitch)
                }
                if (state.soundType.breakSound != SoundEvents.STONE_BREAK) {
                    stateData.addProperty("break_sound_type", Registry.SOUND_EVENT.getId(state.soundType.breakSound))
                }
                if (state.soundType.stepSound != SoundEvents.STONE_STEP) {
                    stateData.addProperty("step_sound_type", Registry.SOUND_EVENT.getId(state.soundType.stepSound))
                }
                if (state.soundType.placeSound != SoundEvents.STONE_PLACE) {
                    stateData.addProperty("place_sound_type", Registry.SOUND_EVENT.getId(state.soundType.placeSound))
                }
                if (state.soundType.hitSound != SoundEvents.STONE_HIT) {
                    stateData.addProperty("hit_sound_type", Registry.SOUND_EVENT.getId(state.soundType.hitSound))
                }
                if (state.soundType.fallSound != SoundEvents.STONE_FALL) {
                    stateData.addProperty("fall_sound_type", Registry.SOUND_EVENT.getId(state.soundType.fallSound))
                }


                if (state.requiresCorrectToolForDrops()) {
                    stateData.addProperty("requires_correct_tool_for_drop", state.requiresCorrectToolForDrops())
                }
                if (!state.canOcclude()) {
                    stateData.addProperty("can_occlude", state.canOcclude())
                }
                stateData.addProperty("destroy_speed", BLOCK_DESTROY_SPEED_FIELD.getFloat(state))


                try {
                    if (colorProperties.size > 0) {
                        val tintColor = DEFAULT_BLOCK_COLORS.getColor(state, null, null)
                        if (tintColor == -1) {
                            throw IllegalStateException()
                        }
                        stateData.addProperty("tint_color", tintColor)
                    }
                } catch (exception: Exception) {
                }

                val propertyData = JsonObject()

                for ((property, stateProperty) in state.values) {
                    val propertyValueName = stateProperty.toString()

                    try {
                        val int = propertyValueName.toInt()
                        propertyData.addProperty(property.name.toLowerCase(), int)
                        continue
                    } catch (exception: Exception) {
                    }

                    try {
                        val boolean = propertyValueName.toBoolean()
                        propertyData.addProperty(property.name.toLowerCase(), boolean)
                        continue
                    } catch (exception: Exception) {
                    }

                    propertyData.addProperty(property.name.toLowerCase(), propertyValueName)

                }

                if (propertyData.size() > 0) {
                    stateData.add("properties", propertyData)
                }

                states.add(Block.getId(state).toString(), stateData)
            }

            blockData.add("states", states)



            data.add(resourceIdentifier.toString(), blockData)
        }
    }

    private val BLOCK_DESTROY_SPEED_FIELD = BlockBehaviour.BlockStateBase::class.java.getDeclaredField("destroySpeed")
    private val BLOCK_HAS_COLLISION_FIELD = BlockBehaviour::class.java.getDeclaredField("hasCollision")
    private val BLOCK_STATE_OWNER_FIELD = StateHolder::class.java.getDeclaredField("owner")

    init {
        BLOCK_DESTROY_SPEED_FIELD.isAccessible = true
        BLOCK_HAS_COLLISION_FIELD.isAccessible = true
        BLOCK_STATE_OWNER_FIELD.isAccessible = true
    }

    private val BLOCK_STATE_REGISTRY: IdMapper<BlockState> = Block.BLOCK_STATE_REGISTRY

    private val DEFAULT_BLOCK_COLORS = BlockColors.createDefault()


}


