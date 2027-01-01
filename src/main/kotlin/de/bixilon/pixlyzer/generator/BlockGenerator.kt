package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.ClientWorld
import de.bixilon.pixlyzer.Names
import net.minecraft.client.color.block.BlockColor
import net.minecraft.client.color.block.BlockColors
import net.minecraft.core.BlockPos
import net.minecraft.core.IdMapper
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.material.FlowingFluid
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.phys.shapes.VoxelShape
import java.util.Locale

object BlockGenerator {
    private val COLORS = BlockColors.createDefault()
    private val PROVIDERS = COLORS.read<IdMapper<BlockColor>>("blockColors")

    /** These tints depend on the position. Minosoft computes them itself. */
    private val TINTS: Map<Block, String> = mapOf(
        "shearing_double_plant_tint" to listOf(Blocks.LARGE_FERN, Blocks.TALL_GRASS),
        "grass_tint" to listOf(Blocks.GRASS_BLOCK, Blocks.FERN, Blocks.SHORT_GRASS, Blocks.POTTED_FERN),
        "foliage_tint" to listOf(Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.VINE),
        "water_tint" to listOf(Blocks.WATER, Blocks.BUBBLE_COLUMN, Blocks.CAULDRON, Blocks.WATER_CAULDRON),
        "sugar_cane_tint" to listOf(Blocks.SUGAR_CANE),
        "lily_pad_tint" to listOf(Blocks.LILY_PAD),
    ).flatMap { (tint, blocks) -> blocks.map { it to "minecraft:$tint" } }.toMap()
    private val POSITION_TINTS = setOf("minecraft:foliage_tint", "minecraft:lily_pad_tint", "minecraft:grass_tint")
    private val FIXED_TINTS = setOf(Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES, Blocks.ATTACHED_MELON_STEM, Blocks.ATTACHED_PUMPKIN_STEM)

    fun generate() = BuiltInRegistries.BLOCK.generate { block ->
        val default = block.defaultBlockState()
        this["explosion_resistance"] = block.explosionResistance
        this["hardness"] = block.defaultDestroyTime()
        this["item"] = BuiltInRegistries.ITEM.getId(block.asItem())
        if (block.friction != 0.6f) this["friction"] = block.friction
        if (block.speedFactor != 1.0f) this["velocity_multiplier"] = block.speedFactor
        if (block.jumpFactor != 1.0f) this["jump_velocity_multiplier"] = block.jumpFactor
        if (default.requiresCorrectToolForDrops()) this["requires_tool"] = true
        if (default.canBeReplaced()) this["replaceable"] = true
        if (block.hasDynamicShape()) this["has_dynamic_shape"] = true
        this["default_state"] = Block.getId(default)
        Names.of(block::class.java).let { if (it != "Block") this["class"] = it }
        this["sound_group"] = SoundGroups.id(default.soundType)

        if (block is LiquidBlock) {
            val fluid = block.read<Fluid>("fluid")
            if (fluid is FlowingFluid) {
                this["still_fluid"] = BuiltInRegistries.FLUID.getId(fluid.source)
                this["flow_fluid"] = BuiltInRegistries.FLUID.getId(fluid.flowing)
            } else {
                this["fluid"] = BuiltInRegistries.FLUID.getId(fluid)
            }
        }

        val tint = TINTS[block]
        tint?.let { this["tint"] = it }
        if (block in FIXED_TINTS) this["tint_color"] = COLORS.getColor(default, null, null, 1)

        val colored = PROVIDERS.byId(BuiltInRegistries.BLOCK.getId(block)) != null && tint !in POSITION_TINTS
        this["states"] = block.stateDefinition.possibleStates.associateTo(data()) { Block.getId(it) to state(block, it, colored) }
    }

    private fun state(block: Block, state: BlockState, colored: Boolean): Data {
        val output = data()
        if (state.lightEmission != 0) output["luminance"] = state.lightEmission
        if (state.isRandomlyTicking) output["is_randomly_ticking"] = true
        if (state.useShapeForLightOcclusion()) output["has_side_transparency"] = true
        if (state.requiresCorrectToolForDrops()) output["requires_tool"] = true
        if (!state.canOcclude()) output["is_opaque"] = false
        if (colored) {
            COLORS.getColor(state, null, null, 0).let { if (it != -1 && it != 0) output["tint_color"] = it }
        }
        if (state.values.isNotEmpty()) {
            output["properties"] = state.values.entries.associateTo(data()) { (property, value) -> property.name.lowercase(Locale.ROOT) to property.typed(value) }
        }

        state.initCache()
        val offset = state.getOffset(ClientWorld.LEVEL, BlockPos.ZERO)
        fun add(name: String, shape: VoxelShape) {
            if (!shape.isEmpty) output[name] = Shapes.id(shape.move(-offset.x, -offset.y, -offset.z))
        }
        add("collision_shape", state.getCollisionShape(ClientWorld.LEVEL, BlockPos.ZERO))
        add("outline_shape", state.getShape(ClientWorld.LEVEL, BlockPos.ZERO))

        if (!block.hasDynamicShape()) {
            val cache = state.read<Any>("cache")
            if (cache.read("solidRender")) output["solid_render"] = true
            if (!cache.read<Boolean>("propagatesSkylightDown")) output["translucent"] = false
            cache.read<Int>("lightBlock").let { if (it != 0) output["light_block"] = it }
            if (cache.read("largeCollisionShape")) output["large_collision_shape"] = true
            if (cache.read("isCollisionShapeFullBlock")) output["is_collision_shape_full_block"] = true
        }
        return output
    }

    private fun Property<*>.typed(value: Comparable<*>): Any = when (value) {
        is Int, is Boolean -> value
        else -> named(value).lowercase(Locale.ROOT)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : Comparable<T>> Property<T>.named(value: Comparable<*>): String = getName(value as T)
}
