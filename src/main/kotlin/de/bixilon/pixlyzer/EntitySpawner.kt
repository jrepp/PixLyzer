package de.bixilon.pixlyzer

import com.mojang.authlib.GameProfile
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.ReflectionUtil.setFinalField
import net.minecraft.client.network.OtherClientPlayerEntity
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityType
import net.minecraft.scoreboard.Scoreboard
import net.minecraft.world.World
import net.minecraft.world.border.WorldBorder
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
            EntityType.PLAYER -> OtherClientPlayerEntity::class.java.getConstructor(levelClass, GameProfile::class.java).newInstance(CLIENT_LEVEL, GameProfile(UUID.randomUUID(), "dummy"))
            EntityType.LIGHTNING_BOLT -> OBJENSIS.newInstance(LIGHTNING_BOLT_CLASS) as Entity
            EntityType.FISHING_BOBBER -> OBJENSIS.newInstance(FISHING_HOOK_CLASS) as Entity
            else -> TODO("Entity type: $entityType")
        }
    }

    private val LIGHTNING_BOLT_CLASS = getClass("net.minecraft.entity.LightningEntity")!!
    private val FISHING_HOOK_CLASS = getClass("net.minecraft.entity.projectile.FishingBobberEntity")!!

    private val levelClass = getClass("net.minecraft.client.world.ClientWorld")

    private val FACTORY_FIELD = getField(EntityType::class.java, "factory")!!

    var OBJENSIS: Objenesis = ObjenesisStd()

    val CLIENT_LEVEL = OBJENSIS.newInstance(levelClass) as World


    init {
        setFinalField(getField(World::class.java, "random")!!, CLIENT_LEVEL, Random())
        setFinalField(getField(World::class.java, "border")!!, CLIENT_LEVEL, WorldBorder())
        setFinalField(getField(World::class.java, "properties")!!, CLIENT_LEVEL, OBJENSIS.newInstance(getClass("net.minecraft.world.level.LevelProperties")))
        setFinalField(getField(levelClass, "scoreboard")!!, CLIENT_LEVEL, Scoreboard())
        getClass("net.minecraft.world.dimension.OverworldDimension")?.let {
            setFinalField(getField(World::class.java, "dimension")!!, CLIENT_LEVEL, OBJENSIS.newInstance(it))
        }
    }

}
