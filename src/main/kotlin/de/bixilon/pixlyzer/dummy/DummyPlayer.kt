package de.bixilon.pixlyzer.dummy

import de.bixilon.pixlyzer.dummy.chunk.DummyGameProfile
import de.bixilon.pixlyzer.dummy.chunk.DummyLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player

object DummyPlayer : Player(
    DummyLevel,
    BlockPos(0, 0, 0),
    0f,
    DummyGameProfile
) {
    override fun isSpectator(): Boolean {
        return false
    }

    override fun isCreative(): Boolean {
        return false
    }
}
