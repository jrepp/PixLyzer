package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util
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


            val render = Util.readJsonMinecraftResource("assets/${resourceIdentifier.namespace}/blockstates/${resourceIdentifier.path}.json")


            render["multipart"]?.asJsonArray?.let {
                val multipart = JsonArray()
                for (condition in it) {
                    check(condition is JsonObject)
                    val conditionOut = JsonObject()
                    condition["when"]?.asJsonObject?.let letWhen@{
                        it["OR"]?.asJsonArray?.let {
                            val propertiesOr = JsonArray()
                            for (or in it) {
                                val propertyOr = JsonObject()
                                for ((property, propertyValue) in or.asJsonObject.entrySet()) {
                                    addJsonWithType(propertyValue.asString, propertyOr, property.toLowerCase())
                                }
                                propertiesOr.add(propertyOr)
                            }
                            conditionOut.add("properties", propertiesOr)
                            return@letWhen
                        }
                        val properties = JsonObject()
                        for ((property, propertyValue) in it.entrySet()) {
                            addJsonWithType(propertyValue.asString, properties, property.toLowerCase())
                        }
                        conditionOut.add("properties", properties)

                    }
                    condition["apply"].let {
                        when (it) {
                            is JsonObject -> {
                                ModelsGenerator.MODELS_TO_GENERATE.add(it["model"].asString)
                            }
                            is JsonArray -> {
                                for (apply in it) {
                                    ModelsGenerator.MODELS_TO_GENERATE.add(apply.asJsonObject["model"].asString)
                                }
                            }
                            else -> {
                                error("Invalid variant json")
                            }
                        }

                        conditionOut.add("apply", it)
                    }

                    multipart.add(conditionOut)
                }

                val renderOut = JsonObject()
                renderOut.add("multipart", multipart)

                blockData.add("render", renderOut)
            }


            val renderVariants: MutableMap<HashMap<String, String>, JsonElement> = mutableMapOf()

            render["variants"]?.asJsonObject?.entrySet()?.let {
                for ((properties, variant) in it) {

                    if (properties.isBlank()) {
                        renderVariants[HashMap()] = variant
                        continue
                    }

                    val propertiesOut: HashMap<String, String> = HashMap()
                    for (split in properties.split(",")) {
                        val splitProperty = split.split("=")
                        propertiesOut[splitProperty[0].toLowerCase()] = splitProperty[1].toLowerCase()
                    }
                    renderVariants[propertiesOut] = variant
                    when (variant) {
                        is JsonObject -> {
                            ModelsGenerator.MODELS_TO_GENERATE.add(variant["model"].asString)
                        }
                        is JsonArray -> {
                            for (element in variant) {
                                ModelsGenerator.MODELS_TO_GENERATE.add(element.asJsonObject["model"].asString)
                            }
                        }
                        else -> {
                            error("Invalid variant json")
                        }
                    }
                }
            }

            val colorProperties = DEFAULT_BLOCK_COLORS.getColoringProperties(block)

            val states = JsonObject()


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
                    addJsonWithType(stateProperty.toString(), propertyData, property.name.toLowerCase())
                }

                if (propertyData.size() > 0) {
                    stateData.add("properties", propertyData)
                }

                // ToDo: Block models

                for ((propertyMap, variant) in renderVariants) {
                    var valid = true
                    for ((propertyName, propertyValue) in propertyMap) {
                        if (propertyData[propertyName]?.asString != propertyValue) {
                            valid = false
                            break
                        }
                    }
                    if (valid) {
                        stateData.add("render", variant)
                    }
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


    fun addJsonWithType(input: String, output: JsonObject, name: String) {
        try {
            output.addProperty(name, Integer.parseInt(input))
            return
        } catch (exception: Exception) {
        }

        try {
            val boolean = when (input) {
                "true" -> true
                "false" -> false
                else -> throw Exception("Not a boolean")
            }
            output.addProperty(name, boolean)
            return
        } catch (exception: Exception) {
        }

        output.addProperty(name, input)
    }

}


