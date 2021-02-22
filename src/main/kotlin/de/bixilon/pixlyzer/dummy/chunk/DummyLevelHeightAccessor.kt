package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.world.level.LevelHeightAccessor

object DummyLevelHeightAccessor : LevelHeightAccessor {
    override fun getHeight(): Int {
        return 0
    }

    override fun getMinBuildHeight(): Int {
        return 0
    }
}
