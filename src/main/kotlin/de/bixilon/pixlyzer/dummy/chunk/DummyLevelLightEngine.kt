package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.chunk.LightChunkGetter
import net.minecraft.world.level.lighting.LevelLightEngine

object DummyLevelLightEngine : LevelLightEngine(DummyLevelLightEngine, true, true), LightChunkGetter {
    override fun getChunkForLighting(p0: Int, p1: Int): BlockGetter? {
        return DummyBlockGetter
    }

    override fun getLevel(): BlockGetter {
        return DummyBlockGetter
    }
}
