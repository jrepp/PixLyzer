package de.bixilon.pixlyzer.dummy.chunk

import de.bixilon.pixlyzer.dummy.DimensionTypeProvider
import de.bixilon.pixlyzer.dummy.DummyProfileFiller
import de.bixilon.pixlyzer.dummy.DummyScoreboard
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.TagContainer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.level.Level
import net.minecraft.world.level.TickList
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkSource
import net.minecraft.world.level.entity.LevelEntityGetter
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.saveddata.maps.MapItemSavedData
import net.minecraft.world.scores.Scoreboard
import java.util.function.Supplier

object DummyLevel : Level(
    DummyWritableLevelData,
    ResourceKey.create(Registry.DIMENSION_REGISTRY, ResourceLocation("dummy")),
    DimensionTypeProvider.DIMENSION_TYPE_OVERWORLD,
    Supplier { DummyProfileFiller },
    false,
    false,
    0L
) {
    override fun getEntities(): LevelEntityGetter<Entity> {
        TODO("Not yet implemented")
    }

    override fun players(): MutableList<out Player> {
        return mutableListOf()
    }

    override fun getShade(p0: Direction?, p1: Boolean): Float {
        return 0f
    }

    override fun getUncachedNoiseBiome(p0: Int, p1: Int, p2: Int): Biome? {
        //return Registry.BIOME.byId(0)!!
        return null
    }

    override fun registryAccess(): RegistryAccess {
        TODO("Not yet implemented")
    }

    override fun getBlockTicks(): TickList<Block> {
        TODO("Not yet implemented")
    }

    override fun getLiquidTicks(): TickList<Fluid> {
        TODO("Not yet implemented")
    }

    override fun getChunkSource(): ChunkSource {
        return DummyChunkSource
    }

    override fun playSound(p0: Player?, p1: Double, p2: Double, p3: Double, p4: SoundEvent?, p5: SoundSource?, p6: Float, p7: Float) {
    }

    override fun playSound(p0: Player?, p1: Entity?, p2: SoundEvent?, p3: SoundSource?, p4: Float, p5: Float) {
    }

    override fun levelEvent(p0: Player?, p1: Int, p2: BlockPos?, p3: Int) {
    }

    override fun gameEvent(p0: Entity?, p1: GameEvent?, p2: BlockPos?) {
    }

    override fun sendBlockUpdated(p0: BlockPos?, p1: BlockState?, p2: BlockState?, p3: Int) {
    }

    override fun getEntity(p0: Int): Entity? {
        return null
    }

    override fun getMapData(p0: String?): MapItemSavedData? {
        return null
    }

    override fun setMapData(p0: String?, p1: MapItemSavedData?) {
    }

    override fun getFreeMapId(): Int {
        return 0
    }

    override fun destroyBlockProgress(p0: Int, p1: BlockPos?, p2: Int) {
    }

    override fun getScoreboard(): Scoreboard {
        return DummyScoreboard
    }

    override fun getRecipeManager(): RecipeManager {
        return RecipeManager()
    }

    override fun getTagManager(): TagContainer {
        TODO("Not yet implemented")
    }

}

