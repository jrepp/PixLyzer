package de.bixilon.pixlyzer.dummy

import de.bixilon.pixlyzer.dummy.chunk.DummyGameProfile
import de.bixilon.pixlyzer.dummy.chunk.DummyLevel
import net.minecraft.world.entity.player.Player

object DummyPlayer : Player(
    DummyLevel,
    DummyGameProfile
) {
    override fun isSpectator(): Boolean {
        return false
    }

    override fun isCreative(): Boolean {
        return false
    }
}
