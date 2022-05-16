package de.bixilon.pixlyzer.generator.generators

import com.mojang.authlib.GameProfile
import de.bixilon.pixlyzer.PixLyzer
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil
import de.bixilon.pixlyzer.util.Util.asCompound
import de.bixilon.pixlyzer.util.Util.compound
import de.bixilon.pixlyzer.util.Util.toCompound
import de.bixilon.pixlyzer.util.Util.toInt
import net.minecraft.client.entity.EntityOtherPlayerMP
import net.minecraft.client.multiplayer.WorldClient
import net.minecraft.entity.Entity
import net.minecraft.entity.EntityList
import net.minecraft.entity.effect.EntityLightningBolt
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.network.datasync.DataParameter
import net.minecraft.scoreboard.Scoreboard
import net.minecraft.util.ResourceLocation
import net.minecraft.world.DimensionType
import net.minecraft.world.World
import net.minecraft.world.border.WorldBorder
import net.minecraft.world.storage.WorldInfo
import org.objenesis.Objenesis
import org.objenesis.ObjenesisStd
import java.lang.reflect.Modifier
import java.util.*

object EntityGenerator : Generator(
    "entities"
) {
    val OBJENSIS: Objenesis = ObjenesisStd()
    private val WORLD = OBJENSIS.newInstance(WorldClient::class.java)
    private val entityClassMappings: MutableMap<Class<out Entity>, List<ResourceLocation>> = mutableMapOf()

    init {
        ReflectionUtil.setFinalField(World::class.java.getDeclaredField("provider"), WORLD, DimensionType.OVERWORLD.createDimension())
        ReflectionUtil.setFinalField(World::class.java.getDeclaredField("worldScoreboard"), WORLD, Scoreboard())
        ReflectionUtil.setFinalField(World::class.java.getDeclaredField("worldBorder"), WORLD, WorldBorder())
        ReflectionUtil.setFinalField(World::class.java.getDeclaredField("worldInfo"), WORLD, WorldInfo(NBTTagCompound()))
    }

    private fun summon(clazz: Class<out Entity>): Entity {
        return when (clazz) {
            EntityLightningBolt::class.java -> EntityLightningBolt(WORLD, 0.0, 0.0, 0.0, true)
            EntityOtherPlayerMP::class.java -> EntityOtherPlayerMP(WORLD, GameProfile(UUID.randomUUID(), "Dummy"))
            else -> clazz.getConstructor(World::class.java).newInstance(WORLD)
        }
    }

    fun getResourceLocation(clazz: Class<out Entity>): List<ResourceLocation> {
        val resourceLocation = when (clazz) {
            EntityLightningBolt::class.java -> ResourceLocation("minecraft:lightning_bolt")
            EntityOtherPlayerMP::class.java -> ResourceLocation("minecraft:player")
            else -> EntityList.REGISTRY.getNameForObject(clazz)!!
        }
        val fixed = fixResourceLocation(resourceLocation)

        if (fixed != resourceLocation) {
            return mutableListOf(fixed, resourceLocation)
        }
        return mutableListOf(resourceLocation)
    }

    override fun generate() {
        val entityClasses: MutableList<Class<out Entity>> = mutableListOf(
            EntityLightningBolt::class.java,
            EntityOtherPlayerMP::class.java
        )

        for (entityClass in EntityList.REGISTRY) {
            entityClasses.add(entityClass)
        }
        for (entityClass in entityClasses) {
            val entityData = compound()
            val resourceLocation = getResourceLocation(entityClass)

            entityData.put("id", EntityList.REGISTRY.getIDForObject(entityClass))
            if (entityData["id"].toInt() == -1) {
                entityData.remove("id")
            }

            val entity = summon(entityClass)
            val entity2 = summon(entityClass)

            entityData.put("width", entity.width)
            entityData.put("height", entity.height)


            // some entities have random values, we can and will ignore these ones


            // ToDo: entityData.addProperty("category", entityType.getEntityCategory(entity).ordinal)


            entityData.put("class", entityClass.simpleName)
            entityClassMappings[entityClass] = resourceLocation

            if (resourceLocation.size > 1) {
                entityData.put("original_resource_locations", resourceLocation[1].toString())
            }

            data.put(resourceLocation[0].toString(), entityData)
        }

        // resolve parents and meta data
        for (entityClass in entityClasses) {

            val entityData = data[getResourceLocation(entityClass)[0].toString()].asCompound()

            generateDataForParents(entityClass, entityData, data)
        }

        // Fix player
        data["minecraft:player"]?.asCompound()?.let { playerJson ->
            fun mergePlayerDate(name: String) {
                data[name]?.asCompound()?.let {
                    for ((key, value) in it) {
                        playerJson.put(key, value)
                    }
                    it.remove("class")
                    it.remove("parent")
                    data.remove(name)
                }
            }
            mergePlayerDate("OtherPlayerMPEntity")
            mergePlayerDate("AbstractClientPlayerEntity")
            mergePlayerDate("PlayerEntity")
            playerJson.put("class", "PlayerEntity")
        }
    }

    private fun generateDataForParents(clazz: Class<out Entity>, entityData: MutableMap<Any, Any>, data: MutableMap<Any, Any>) {
        if (entityData.containsKey("parent")) {
            return
        }
        generateMetaData(clazz).let {
            if (it.isNotEmpty()) {
                entityData.put("meta", it)
            }
        }
        val superClass: Class<*> = clazz.superclass
        if (superClass != Object::class.java) {
            entityData.put("parent", correctClassName(superClass.simpleName))

            val parentEntityName = if (entityClassMappings[superClass] == null) {
                // abstract class
                correctClassName(superClass.simpleName)
            } else {
                entityClassMappings[superClass].toString()
            }

            var parentData = data[parentEntityName]?.toCompound()

            if (parentData == null) {
                parentData = compound()
                data.put(parentEntityName, parentData)
            }


            generateDataForParents(superClass as Class<out Entity>, parentData, data)
        }
    }

    private fun correctClassName(className: String): String {
        return when (val suffixedName = className.removePrefix("Entity") + "Entity") {
            "AgableMob" -> "AgeableMob"
            "class_4985" -> "StriderEntity"
            "class_4836" -> "PiglinEntity"
            else -> suffixedName
        }
    }

    private fun generateMetaData(clazz: Class<out Entity>): MutableMap<Any, Any> {
        val json = compound()

        for (field in clazz.declaredFields) {
            if (field.type != DataParameter::class.java && field.type != Array::class.java) {
                continue
            }
            if (!Modifier.isStatic(field.modifiers)) {
                continue
            }
            field.isAccessible = true
            val correctClassName = correctClassName(clazz.simpleName)
            val value = field.get(null)


            fun addDataAccessor(dataAccessor: DataParameter<*>, name: String) {
                val entityClazzData = PixLyzer.ENTITY_DATA_MAPPING[correctClassName]?.asCompound() ?: error("Can not find entity: $correctClassName")
                val entityData = entityClazzData["data"].asCompound()
                val realFieldName = entityData[name]?.toString() ?: error("Can not find meta data field $name for $correctClassName")
                json.put(realFieldName, dataAccessor.id)
            }

            if (value is Array<*>) {
                try {
                    for ((index, dataAccessor) in value.withIndex()) {
                        addDataAccessor(dataAccessor as DataParameter<*>, field.name + "[$index]")
                    }
                } catch (exception: ClassCastException) {
                    continue
                }
            }
            addDataAccessor(value as DataParameter<*>, field.name)
        }

        return json
    }
}
