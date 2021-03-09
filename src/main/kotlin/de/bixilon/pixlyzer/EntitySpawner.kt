package de.bixilon.pixlyzer

import com.mojang.authlib.GameProfile
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.ReflectionUtil.setFinalField
import net.minecraft.client.player.RemotePlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.level.border.WorldBorder
import net.minecraft.world.scores.Scoreboard
import org.objenesis.Objenesis
import org.objenesis.ObjenesisStd
import java.util.*


object EntitySpawner {

    fun summonEntity(entityType: EntityType<*>): Entity {
        val factory = FACTORY_FIELD.get(entityType) as EntityType.EntityFactory<Entity>
        val entity = factory.create(entityType as EntityType<Entity>?, CLIENT_LEVEL)


        if (entity != null) {
            return entity
        }
        return when (entityType) {
            EntityType.PLAYER -> RemotePlayer::class.java.getConstructor(levelClass, GameProfile::class.java).newInstance(CLIENT_LEVEL, GameProfile(UUID.randomUUID(), "dummy"))
            EntityType.LIGHTNING_BOLT -> OBJENSIS.newInstance(LIGHTNING_BOLT_CLASS) as Entity
            EntityType.FISHING_BOBBER -> OBJENSIS.newInstance(FISHING_HOOK_CLASS) as Entity
            else -> TODO("Entity type: $entityType")
        }
    }

    private val LIGHTNING_BOLT_CLASS = getClass("net.minecraft.world.entity.global.LightningBolt", "net.minecraft.world.entity.LightningBolt")!!
    private val FISHING_HOOK_CLASS = getClass("net.minecraft.world.entity.fishing.FishingHook", "net.minecraft.world.entity.projectile.FishingHook")!!

    private val levelClass = getClass("net.minecraft.client.multiplayer.ClientLevel", "net.minecraft.client.multiplayer.MultiPlayerLevel")

    private val FACTORY_FIELD = getField(EntityType::class.java, "factory")!!

    var OBJENSIS: Objenesis = ObjenesisStd()

    val CLIENT_LEVEL = OBJENSIS.newInstance(levelClass) as Level


    init {
        setFinalField(getField(Level::class.java, "random")!!, CLIENT_LEVEL, Random())
        setFinalField(getField(Level::class.java, "worldBorder")!!, CLIENT_LEVEL, WorldBorder())
        setFinalField(getField(Level::class.java, "levelData")!!, CLIENT_LEVEL, OBJENSIS.newInstance(getClass("net.minecraft.world.level.storage.PrimaryLevelData", "net.minecraft.world.level.storage.LevelData")))
        setFinalField(getField(levelClass, "scoreboard")!!, CLIENT_LEVEL, Scoreboard())
        getClass("net.minecraft.world.level.dimension.NormalDimension")?.let {
            setFinalField(getField(Level::class.java, "dimension")!!, CLIENT_LEVEL, OBJENSIS.newInstance(it))
        }
    }

}
