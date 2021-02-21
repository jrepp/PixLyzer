package de.bixilon.pixlyzer

import de.bixilon.pixlyzer.dummy.DummyPlayer
import de.bixilon.pixlyzer.dummy.chunk.DummyLevel
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.fishing.FishingHook
import net.minecraft.world.entity.global.LightningBolt

object EntitySpawner {

    fun summonEntity(entityType: EntityType<*>): Entity {
        var entity = entityType.spawn(DummyLevel, null, DummyPlayer, BlockPos(0, 0, 0), MobSpawnType.COMMAND, true, true)

        if (entity == null) {
            entity = when (entityType) {
                EntityType.PLAYER -> DummyPlayer
                EntityType.LIGHTNING_BOLT -> LightningBolt(DummyLevel, 0.0, 0.0, 0.0, false)
                EntityType.FISHING_BOBBER -> FishingHook(DummyPlayer, DummyLevel, 0, 0)
                else -> entity
            }
        }
        if (entity == null) {
            error("Can not spawn entity ${Registry.ENTITY_TYPE.getKey(entityType)}")
        }
        return entity
    }
}
