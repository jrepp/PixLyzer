package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.EntitySpawner
import de.bixilon.pixlyzer.PixLyzer
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getClass
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.player.RemotePlayer
import net.minecraft.core.Registry
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeInstance
import java.lang.reflect.Modifier

object EntityGenerator : Generator(
    "entities"
) {
    private val entityClassMappings: MutableMap<Class<out Entity>, ResourceLocation> = mutableMapOf()

    override fun generate() {
        for (entityType in Registry.ENTITY_TYPE) {
            val resourceIdentifier = Registry.ENTITY_TYPE.getKey(entityType)
            val entityData = JsonObject()
            entityData.addProperty("id", Registry.ENTITY_TYPE.getId(entityType))
            entityType.descriptionId?.let {
                entityData.addProperty("description_id", it)
            }
            entityData.addProperty("category", entityType.category.ordinal)
            entityData.addProperty("serialize", entityType.canSerialize())
            entityData.addProperty("summon", entityType.canSummon())
            entityData.addProperty("fire_immune", entityType.fireImmune())
            entityData.addProperty("can_spawn_far_from_player", entityType.canSpawnFarFromPlayer())

            entityType.defaultLootTable?.let {
                entityData.addProperty("loot_table", it.toString())
            }

            entityData.addProperty("width", entityType.dimensions.width)
            entityData.addProperty("height", entityType.dimensions.height)
            entityData.addProperty("size_fixed", entityType.dimensions.fixed)

            val entity = EntitySpawner.summonEntity(entityType)
            val entity2 = EntitySpawner.summonEntity(entityType)
            // some entities have random values, we can and will ignore these ones

            if (entity is LivingEntity && entity2 is LivingEntity) {
                for ((resourceLocation, attribute) in ATTRIBUTE_MAP) {
                    val attributes = LIVING_ENTITY_GET_ATTRIBUTES_METHOD.invoke(entity) ?: continue
                    val instance = BASE_ATTRIBUTE_MAP_GET_INSTANCE_METHOD.invoke(attributes, attribute) as AttributeInstance? ?: continue
                    val value = ATTRIBUTE_INSTANCE_BASE_VALUE_METHOD.invoke(instance) as Double

                    val attributes2 = LIVING_ENTITY_GET_ATTRIBUTES_METHOD.invoke(entity2) ?: continue
                    val instance2 = BASE_ATTRIBUTE_MAP_GET_INSTANCE_METHOD.invoke(attributes2, attribute) as AttributeInstance? ?: continue
                    val value2 = ATTRIBUTE_INSTANCE_BASE_VALUE_METHOD.invoke(instance2) as Double
                    if (value != value2) {
                        continue
                    }
                    entityData.addProperty(resourceLocation, value)
                }

                //       entity.getEatingSound(ItemStack.EMPTY)?.let {
                //           if (it != SoundEvents.GENERIC_EAT) {
                //               entityData.addProperty("eating_sound", Registry.SOUND_EVENT.getId(it))
                //           }
                //       }
            }

            val entityClass = entity::class.java

            entityData.addProperty("class", entityClass.simpleName)
            entityClassMappings[entityClass] = resourceIdentifier

            data.add(resourceIdentifier.toString(), entityData)
        }

        // resolve parents and meta data
        for (entityType in Registry.ENTITY_TYPE) {
            val entity: Entity
            try {
                entity = EntitySpawner.summonEntity(entityType)
            } catch (exception: Exception) {
                continue
            }
            val entityClass = entity::class.java

            val entityData = data[Registry.ENTITY_TYPE.getKey(entityType).toString()]!!.asJsonObject

            generateMetaDataForParents(entityClass, entityData, data)
        }

        // Fix player
        data["minecraft:player"]?.asJsonObject?.let { playerJson ->
            fun mergePlayerDate(name: String) {
                data[name]?.asJsonObject?.let {
                    for ((key, value) in it.entrySet()) {
                        playerJson.add(key, value)
                    }
                    it.remove("class")
                    it.remove("parent")
                    data.remove(name)
                }
            }
            mergePlayerDate(RemotePlayer::class.simpleName.toString())
            mergePlayerDate(AbstractClientPlayer::class.simpleName.toString())
            mergePlayerDate("Player")
            playerJson.addProperty("class", "Player")
        }
    }

    private fun generateMetaDataForParents(clazz: Class<out Entity>, entityData: JsonObject, data: JsonObject) {
        if (entityData.has("parent")) {
            return
        }
        generateMetaData(clazz).let {
            if (it.size() > 0) {
                entityData.add("meta", it)
            }
        }
        val superClass: Class<*> = clazz.superclass
        if (superClass != Object::class.java) {
            entityData.addProperty("parent", correctClassName(superClass.simpleName))

            val parentEntityName = if (entityClassMappings[superClass] == null) {
                // abstract class
                correctClassName(superClass.simpleName)
            } else {
                entityClassMappings[superClass].toString()
            }

            var parentData: JsonObject? = data[parentEntityName]?.asJsonObject

            if (parentData == null) {
                parentData = JsonObject()
                data.add(parentEntityName, parentData)
            }


            generateMetaDataForParents(superClass as Class<out Entity>, parentData, data)
        }
    }

    private fun correctClassName(className: String): String {
        return when (className) {
            "AgableMob" -> "AgeableMob"
            else -> className
        }
    }

    private fun generateMetaData(clazz: Class<out Entity>): JsonObject {
        val json = JsonObject()

        for (field in clazz.declaredFields) {
            if (field.type != EntityDataAccessor::class.java) {
                continue
            }
            field.isAccessible = true
            val dataAccessor: EntityDataAccessor<*> = field.get(null) as EntityDataAccessor<*>
            val entityClazzData = PixLyzer.ENTITY_META_DATA_MAPPING[correctClassName(clazz.simpleName)]?.asJsonObject ?: error("Can not find entity: " + correctClassName(clazz.simpleName))
            val entityData = entityClazzData["data"].asJsonObject
            val realFieldName = entityData[field.name]?.asString ?: error("Can not find meta data field ${field.name} for ${clazz.simpleName}")
            json.addProperty(realFieldName, dataAccessor.id)
        }

        return json
    }

    private val ATTRIBUTE_CLASS = getClass("net.minecraft.world.entity.ai.attributes.Attributes", "net.minecraft.world.entity.monster.SharedMonsterAttributes")!!

    private val ATTRIBUTE_MAP: Map<String, Attribute> = getAttributes()

    private val BASE_ATTRIBUTE_MAP_CLASS = getClass("net.minecraft.world.entity.ai.attributes.AttributeMap", "net.minecraft.world.entity.ai.attributes.BaseAttributeMap")!!

    private val BASE_ATTRIBUTE_MAP_GET_INSTANCE_METHOD = BASE_ATTRIBUTE_MAP_CLASS.getDeclaredMethod("getInstance", Attribute::class.java)

    private val LIVING_ENTITY_GET_ATTRIBUTES_METHOD = LivingEntity::class.java.getDeclaredMethod("getAttributes")

    private val ATTRIBUTE_INSTANCE_CLASS = getClass("net.minecraft.world.entity.ai.attributes.AttributeInstance")!!

    private val ATTRIBUTE_INSTANCE_BASE_VALUE_METHOD = ATTRIBUTE_INSTANCE_CLASS.getMethod("getBaseValue")


    private fun getAttributes(): Map<String, Attribute> {
        val attributeRegistryField = getField(Registry::class.java, "ATTRIBUTE", "ATTRIBUTES")
        val attributeNameField = try {
            Attribute::class.java.getMethod("getName")
        } catch (exception: NoSuchMethodException) {
            null
        }
        val ret: MutableMap<String, Attribute> = mutableMapOf()
        for (field in ATTRIBUTE_CLASS.declaredFields) {
            if (field.type != Attribute::class.java) {
                continue
            }
            if (!Modifier.isStatic(field.modifiers)) {
                continue
            }
            val attribute = field.get(null) as Attribute
            attributeNameField?.let {
                ret[it.invoke(attribute) as String] = attribute
            } ?: let {
                val registry = attributeRegistryField!!.get(null) as Registry<*>
                val method = attributeRegistryField.type.getMethod("getKey", Object::class.java)
                ret[method.invoke(registry, attribute).toString()] = attribute
            }

        }
        return ret
    }

    fun getKeyFromMobEffect(attribute: Attribute): String {
        for ((resourceLocation, found) in ATTRIBUTE_MAP) {
            if (found == attribute) {
                return resourceLocation
            }
        }
        TODO()
    }
}
