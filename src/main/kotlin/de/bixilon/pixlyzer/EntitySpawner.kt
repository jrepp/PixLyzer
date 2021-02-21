package de.bixilon.pixlyzer

import de.bixilon.pixlyzer.dummy.DummyPlayer
import de.bixilon.pixlyzer.dummy.chunk.DummyLevel
import net.minecraft.core.Registry
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.projectile.FishingHook

object EntitySpawner {

    fun summonEntity(entityType: EntityType<*>): Entity {
        var entity = entityType.create(DummyLevel)

        if (entity == null) {
            entity = when (entityType) {
                EntityType.PLAYER -> DummyPlayer
                EntityType.LIGHTNING_BOLT -> LightningBolt(EntityType.LIGHTNING_BOLT, DummyLevel)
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
