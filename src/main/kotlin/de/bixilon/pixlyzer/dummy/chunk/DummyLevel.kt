package de.bixilon.pixlyzer.dummy.chunk

import de.bixilon.pixlyzer.dummy.DummyProfileFiller
import de.bixilon.pixlyzer.dummy.DummyScoreboard
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.TagManager
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.level.*
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.saveddata.maps.MapItemSavedData
import net.minecraft.world.level.storage.LevelData
import net.minecraft.world.scores.Scoreboard
import java.util.function.BiFunction

object DummyLevel : Level(
    LevelData(LevelSettings(0, GameType.CREATIVE, true, true, LevelType.CUSTOMIZED), "lol"),
    Registry.DIMENSION_TYPE.get(ResourceLocation("overworld")),
    BiFunction { t, u ->
        DummyChunkSource
    },
    DummyProfileFiller,
    false
) {
    override fun players(): MutableList<out Player> {
        return mutableListOf()
    }

    override fun getUncachedNoiseBiome(p0: Int, p1: Int, p2: Int): Biome {
        return Registry.BIOME.byId(0)!!
    }

    override fun getBlockTicks(): TickList<Block> {
        TODO("Not yet implemented")
    }

    override fun getLiquidTicks(): TickList<Fluid> {
        TODO("Not yet implemented")
    }

    override fun playSound(p0: Player?, p1: Double, p2: Double, p3: Double, p4: SoundEvent?, p5: SoundSource?, p6: Float, p7: Float) {
    }

    override fun playSound(p0: Player?, p1: Entity?, p2: SoundEvent?, p3: SoundSource?, p4: Float, p5: Float) {
    }

    override fun levelEvent(p0: Player?, p1: Int, p2: BlockPos?, p3: Int) {
    }

    override fun sendBlockUpdated(p0: BlockPos?, p1: BlockState?, p2: BlockState?, p3: Int) {
    }

    override fun getEntity(p0: Int): Entity? {
        return null
    }

    override fun getMapData(p0: String?): MapItemSavedData? {
        return null
    }

    override fun setMapData(p0: MapItemSavedData?) {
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
        TODO("Not yet implemented")
    }

    override fun getTagManager(): TagManager {
        TODO("Not yet implemented")
    }
}
