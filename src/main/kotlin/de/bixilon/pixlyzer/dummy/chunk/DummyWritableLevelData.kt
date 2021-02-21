package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.world.Difficulty
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.storage.WritableLevelData

object DummyWritableLevelData : WritableLevelData {
    override fun getXSpawn(): Int {
        return 0
    }

    override fun getYSpawn(): Int {
        return 0
    }

    override fun getZSpawn(): Int {
        return 0
    }

    override fun getSpawnAngle(): Float {
        return 0f
    }

    override fun getGameTime(): Long {
        return 0L
    }

    override fun getDayTime(): Long {
        return 0L
    }

    override fun isThundering(): Boolean {
        return false
    }

    override fun isRaining(): Boolean {
        return false
    }

    override fun setRaining(p0: Boolean) {
    }

    override fun isHardcore(): Boolean {
        return false
    }

    override fun getGameRules(): GameRules {
        return GameRules()
    }

    override fun getDifficulty(): Difficulty {
        return Difficulty.HARD
    }

    override fun isDifficultyLocked(): Boolean {
        return false
    }

    override fun setXSpawn(p0: Int) {
    }

    override fun setYSpawn(p0: Int) {
    }

    override fun setZSpawn(p0: Int) {
    }

    override fun setSpawnAngle(p0: Float) {
    }
}
