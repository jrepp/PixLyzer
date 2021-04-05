package de.bixilon.pixlyzer

import com.mojang.authlib.GameProfile
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.ReflectionUtil.setFinalField
import net.minecraft.client.network.OtherClientPlayerEntity
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityType
import net.minecraft.entity.EyeOfEnderEntity
import net.minecraft.entity.decoration.ItemFrameEntity
import net.minecraft.entity.projectile.ArrowEntity
import net.minecraft.entity.projectile.SpectralArrowEntity
import net.minecraft.entity.projectile.thrown.*
import net.minecraft.scoreboard.Scoreboard
import net.minecraft.world.World
import net.minecraft.world.border.WorldBorder
import org.objenesis.Objenesis
import org.objenesis.ObjenesisStd
import java.util.*


object EntitySpawner {

    fun summonEntity(entityType: EntityType<*>): Entity {
        when (entityType) {
            EntityType.PLAYER -> return OtherClientPlayerEntity::class.java.getConstructor(levelClass, GameProfile::class.java).newInstance(CLIENT_LEVEL, GameProfile(UUID.randomUUID(), "dummy"))
            EntityType.LIGHTNING_BOLT -> return OBJENSIS.newInstance(LIGHTNING_BOLT_CLASS) as Entity
            EntityType.FISHING_BOBBER -> return OBJENSIS.newInstance(FISHING_HOOK_CLASS) as Entity
            EntityType.ITEM_FRAME -> return OBJENSIS.newInstance(ItemFrameEntity::class.java) as Entity
        }

        val entity = try {
            ENTITY_CREATE_METHOD?.invoke(FACTORY_FIELD.get(entityType), entityType, CLIENT_LEVEL) as Entity?
        } catch (exception: Throwable) {
            exception.printStackTrace()
            null // ToDo
        }


        if (entity != null) {
            return entity
        }

        // ToDo: This crashed in 21w13a?
        when (entityType) {
            EntityType.EGG -> return OBJENSIS.newInstance(EggEntity::class.java) as Entity
            EntityType.SNOWBALL -> return OBJENSIS.newInstance(SnowballEntity::class.java) as Entity
            EntityType.ENDER_PEARL -> return OBJENSIS.newInstance(EnderPearlEntity::class.java) as Entity
            EntityType.EYE_OF_ENDER -> return OBJENSIS.newInstance(EyeOfEnderEntity::class.java) as Entity
            EntityType.EXPERIENCE_BOTTLE -> return OBJENSIS.newInstance(ExperienceBottleEntity::class.java) as Entity
            EntityType.POTION -> return OBJENSIS.newInstance(PotionEntity::class.java) as Entity
            EntityType.ARROW -> return OBJENSIS.newInstance(ArrowEntity::class.java) as Entity
            EntityType.SPECTRAL_ARROW -> return OBJENSIS.newInstance(SpectralArrowEntity::class.java) as Entity
        }

        TODO("Entity type: $entityType")
    }


    private val LIGHTNING_BOLT_CLASS = getClass("net.minecraft.entity.LightningEntity")!!
    private val FISHING_HOOK_CLASS = getClass("net.minecraft.entity.projectile.FishingBobberEntity")!!

    private val levelClass = getClass("net.minecraft.client.world.ClientWorld")

    private val FACTORY_FIELD = getField(EntityType::class.java, "factory")!!

    private val ENTITY_CREATE_METHOD = try {
        getClass("net.minecraft.entity.EntityType\$EntityFactory")?.getDeclaredMethod("create", EntityType::class.java, World::class.java)
    } catch (exception: Exception) {
        null
    }

    private val LEGACY_ENTITY_CREATE_METHOD = try {
        getClass("net.minecraft.entity.EntityType\$EntityFactory")?.getDeclaredMethod("create", EntityType::class.java, World::class.java)
    } catch (exception: Exception) {
        null
    }

    var OBJENSIS: Objenesis = ObjenesisStd()

    private val CLIENT_LEVEL = OBJENSIS.newInstance(levelClass) as World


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
