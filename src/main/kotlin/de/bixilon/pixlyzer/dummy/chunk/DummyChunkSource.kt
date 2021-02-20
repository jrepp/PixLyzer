package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.ChunkSource
import net.minecraft.world.level.chunk.ChunkStatus
import net.minecraft.world.level.lighting.LevelLightEngine
import java.util.function.BooleanSupplier

object DummyChunkSource : ChunkSource() {
    override fun getLevel(): BlockGetter {
        return DummyBlockGetter
    }

    override fun getChunk(p0: Int, p1: Int, p2: ChunkStatus?, p3: Boolean): ChunkAccess? {
        return DummyLevelChunk
    }

    override fun tick(p0: BooleanSupplier?) {
    }

    override fun gatherStats(): String {
        return ""
    }

    override fun getLightEngine(): LevelLightEngine {
        return DummyLevelLightEngine
    }
}
