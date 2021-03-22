package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util
import net.minecraft.client.color.block.BlockColors
import net.minecraft.core.IdMapper
import net.minecraft.core.Registry
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateHolder
import net.minecraft.world.phys.shapes.VoxelShape

object BlockGenerator : Generator(
    "blocks"
) {
    val VOXEL_SHAPES: MutableMap<String, Pair<Int, VoxelShape>> = mutableMapOf()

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
            BLOCK_SPEED_FACTOR_FIELD?.getFloat(block)?.let {
                if (it != 1.0f) {
                    blockData.addProperty("speed_factor", it)
                }
            }
            BLOCK_JUMP_FACTOR_FIELD?.getFloat(block)?.let {
                if (it != 1.0f) {
                    blockData.addProperty("jump_factor", it)
                }
            }
            blockData.addProperty("default_state", Block.getId(block.defaultBlockState()))
            if (block.hasDynamicShape()) {
                blockData.addProperty("has_dynamic_shape", block.hasDynamicShape())
            }
            try {
                blockData.addProperty("destroy_speed", BLOCK_DESTROY_SPEED_FIELD.getFloat(block))
            } catch (exception: IllegalArgumentException) {
            }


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
                        addBlockModel(it)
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

                    addBlockModel(variant)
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
                stateData.addProperty("sound_type_volume", state.soundType.volume)
                stateData.addProperty("sound_type_volume", state.soundType.pitch)
                stateData.addProperty("break_sound_type", Registry.SOUND_EVENT.getId(state.soundType.breakSound))
                stateData.addProperty("step_sound_type", Registry.SOUND_EVENT.getId(state.soundType.stepSound))
                stateData.addProperty("place_sound_type", Registry.SOUND_EVENT.getId(state.soundType.placeSound))
                stateData.addProperty("hit_sound_type", Registry.SOUND_EVENT.getId(state.soundType.hitSound))
                stateData.addProperty("fall_sound_type", Registry.SOUND_EVENT.getId(state.soundType.fallSound))


                REQUIRES_CORRECT_TOOL_FOR_DROP_FIELDS?.let {
                    stateData.addProperty("requires_correct_tool_for_drop", it.getBoolean(state))
                }

                if (!state.canOcclude()) {
                    stateData.addProperty("can_occlude", state.canOcclude())
                }
                try {
                    stateData.addProperty("destroy_speed", BLOCK_DESTROY_SPEED_FIELD.getFloat(state))
                } catch (exception: IllegalArgumentException) {
                }


                stateData.addProperty("material", MaterialGenerator.MATERIALS.inverse()[state.material].toString())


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
                    val propertyValue = (PROPERTY_NAME_METHOD.invoke(property) as String).toLowerCase()
                    val propertyName = stateProperty.toString().toLowerCase()
                    addJsonWithType(propertyName, propertyData, propertyValue)
                }

                if (propertyData.size() > 0) {
                    stateData.add("properties", propertyData)
                }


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

                check(stateData.has("render") || blockData.has("render")) {
                    "Block state ($resourceIdentifier: $stateData) has no model!"
                }

                if (!block.hasDynamicShape()) {
                    // cache
                    // ToDo: Still need this data on dynamic shapes :(
                    state.initCache()

                    val cache = BLOCK_STATE_CACHE_FIELD.get(state)

                    CACHE_SOLID_RENDER_FIELD.getBoolean(cache).let {
                        if (!it) {
                            return@let
                        }
                        stateData.addProperty("solid_render", it)
                    }

                    CACHE_PROPAGATES_SKYLIGHT_DOWN_FIELD.getBoolean(cache).let {
                        if (it) {
                            return@let
                        }

                        stateData.addProperty("propagates_skylight_down", CACHE_PROPAGATES_SKYLIGHT_DOWN_FIELD.getBoolean(cache))
                    }

                    CACHE_LIGHT_BLOCK_FIELD.getInt(cache).let {
                        if (it == 0) {
                            return@let
                        }
                        stateData.addProperty("light_block", it)
                    }

                    LARGE_COLLISION_SHAPE_FIELD.getBoolean(cache).let {
                        if (!it) {
                            return@let
                        }
                        stateData.addProperty("large_collision_shape", it)
                    }
                    IS_COLLISION_SHAPE_FULL_BLOCK.getBoolean(cache).let {
                        if (!it) {
                            return@let
                        }
                        stateData.addProperty("is_collision_shape_full_block", it)
                    }

                    (CACHE_OCCLUSION_SHAPES_FIELD.get(cache) as Array<VoxelShape>?)?.let {
                        val occlusionJson = JsonArray()
                        for (voxelShape in it) {
                            occlusionJson.add(getOrAddVoxelShape(voxelShape))
                        }
                        val firstFace = occlusionJson[0].asInt
                        var allTheSame = true
                        for (face in occlusionJson) {
                            if (face.asInt != firstFace) {
                                allTheSame = false
                                break
                            }
                        }
                        if (allTheSame) {
                            stateData.addProperty("occlusion_shapes", firstFace)
                        } else {
                            stateData.add("occlusion_shapes", occlusionJson)
                        }

                    }

                    (CACHE_COLLISION_SHAPES_FIELD.get(cache) as VoxelShape?)?.let {
                        if (it.isEmpty) {
                            return@let
                        }
                        stateData.addProperty("collision_shapes", getOrAddVoxelShape(it))
                    }
                    (IS_FACE_STURDY.get(cache) as BooleanArray?)?.let {
                        if (allTheSame(it)) {
                            stateData.addProperty("is_sturdy", it[0])
                            return@let
                        }

                        val sturdy = JsonArray()

                        for (bool in it) {
                            sturdy.add(bool)
                        }
                        stateData.add("is_sturdy", sturdy)
                    }
                }

                states.add(Block.getId(state).toString(), stateData)
            }

            blockData.add("states", states)



            data.add(resourceIdentifier.toString(), blockData)
        }
    }

    private val PROPERTY_METHOD = getClass("net.minecraft.world.level.block.state.properties.Property")!!

    private val PROPERTY_NAME_METHOD = PROPERTY_METHOD.getDeclaredMethod("getName")

    private fun getOrAddVoxelShape(voxelShape: VoxelShape): Int {
        val string = voxelShape.toString()
        VOXEL_SHAPES[string]?.let {
            return it.first
        }

        val pair = Pair(VOXEL_SHAPES.size, voxelShape)

        VOXEL_SHAPES[string] = pair
        println(voxelShape)
        return pair.first
    }

    private fun allTheSame(array: BooleanArray): Boolean {
        val firstValue = array[0]
        for (value in array) {
            if (value != firstValue) {
                return false
            }
        }
        return true
    }

    private val BLOCK_STATE_BASE_CLASS = getClass("net.minecraft.world.level.block.state.BlockBehaviour\$BlockStateBase", "net.minecraft.world.level.block.state.BlockState")!!
    private val BLOCK_DESTROY_SPEED_FIELD = getField(BLOCK_STATE_BASE_CLASS, "destroySpeed") ?: getField(Block::class.java, "destroySpeed")!!
    private val BLOCK_STATE_OWNER_FIELD = getField(StateHolder::class.java, "owner") ?: getField(getClass("net.minecraft.world.level.block.state.AbstractStateHolder"), "owner")!!
    private val BLOCK_STATE_CACHE_FIELD = BLOCK_STATE_BASE_CLASS.getDeclaredField("cache")

    private val REQUIRES_CORRECT_TOOL_FOR_DROP_FIELDS = getField(BlockState::class.java, "requiresCorrectToolForDrops")

    private lateinit var BLOCK_STATE_CACHE_CLASS: Class<*>

    init {
        for (clazz in BLOCK_STATE_BASE_CLASS.declaredClasses) {
            if (clazz.name == "net.minecraft.world.level.block.state.BlockBehaviour\$BlockStateBase\$Cache" || clazz.name == "net.minecraft.world.level.block.state.BlockState\$Cache") {
                BLOCK_STATE_CACHE_CLASS = clazz
                break
            }
        }
    }

    private val CACHE_SOLID_RENDER_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("solidRender")
    private val CACHE_PROPAGATES_SKYLIGHT_DOWN_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("propagatesSkylightDown")
    private val CACHE_LIGHT_BLOCK_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("lightBlock")
    private val CACHE_OCCLUSION_SHAPES_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("occlusionShapes")
    private val CACHE_COLLISION_SHAPES_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("collisionShape")
    private val LARGE_COLLISION_SHAPE_FIELD = BLOCK_STATE_CACHE_CLASS.getDeclaredField("largeCollisionShape")
    private val IS_FACE_STURDY = getField(BLOCK_STATE_CACHE_CLASS, "faceSturdy", "isFaceSturdy")!!
    private val IS_COLLISION_SHAPE_FULL_BLOCK = BLOCK_STATE_CACHE_CLASS.getDeclaredField("isCollisionShapeFullBlock")


    private val BLOCK_SPEED_FACTOR_FIELD = getField(Block::class.java, "speedFactor")
    private val BLOCK_JUMP_FACTOR_FIELD = getField(Block::class.java, "jumpFactor")


    init {
        BLOCK_DESTROY_SPEED_FIELD.isAccessible = true
        BLOCK_STATE_CACHE_FIELD.isAccessible = true

        CACHE_SOLID_RENDER_FIELD.isAccessible = true
        CACHE_PROPAGATES_SKYLIGHT_DOWN_FIELD.isAccessible = true
        CACHE_LIGHT_BLOCK_FIELD.isAccessible = true
        CACHE_OCCLUSION_SHAPES_FIELD.isAccessible = true
        CACHE_COLLISION_SHAPES_FIELD.isAccessible = true
        LARGE_COLLISION_SHAPE_FIELD.isAccessible = true
        IS_FACE_STURDY.isAccessible = true
        IS_COLLISION_SHAPE_FULL_BLOCK.isAccessible = true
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

    private fun addBlockModel(json: JsonElement) {
        when (json) {
            is JsonObject -> {
                ModelsGenerator.MODELS_TO_GENERATE.add(json["model"].asString)
            }
            is JsonArray -> {
                for (element in json) {
                    ModelsGenerator.MODELS_TO_GENERATE.add(element.asJsonObject["model"].asString)
                }
            }
            else -> {
                error("Invalid variant json")
            }
        }
    }
}

