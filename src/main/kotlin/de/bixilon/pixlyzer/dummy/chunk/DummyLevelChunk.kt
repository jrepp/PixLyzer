package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.chunk.ChunkBiomeContainer
import net.minecraft.world.level.chunk.LevelChunk

object DummyLevelChunk : LevelChunk(DummyLevel, ChunkPos(0, 0), ChunkBiomeContainer(BiomeIdMap, DummyLevelHeightAccessor, intArrayOf(0)))
