package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.PixLyzer
import de.bixilon.pixlyzer.dummy.DummyPlayer
import de.bixilon.pixlyzer.dummy.chunk.DummyLevel
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.fishing.FishingHook
import net.minecraft.world.entity.global.LightningBolt
import net.minecraft.world.entity.monster.SharedMonsterAttributes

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

            val entity = summonEntity(entityType)
            val entity2 = summonEntity(entityType)
            // some entities have random values, we can and will ignore these ones

            if (entity is LivingEntity && entity2 is LivingEntity) {
                entity.attributes.getInstance(SharedMonsterAttributes.MAX_HEALTH)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.MAX_HEALTH)?.value) {
                        return
                    }
                    entityData.addProperty("max_health", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.FOLLOW_RANGE)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.FOLLOW_RANGE)?.value) {
                        return
                    }
                    entityData.addProperty("follow_range", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.MOVEMENT_SPEED)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.MOVEMENT_SPEED)?.value) {
                        return
                    }
                    entityData.addProperty("movement_speed", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.FLYING_SPEED)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.FLYING_SPEED)?.value) {
                        return
                    }
                    entityData.addProperty("flying_speed", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.ATTACK_DAMAGE)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.ATTACK_DAMAGE)?.value) {
                        return
                    }
                    entityData.addProperty("attack_damage", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.ARMOR)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.ARMOR)?.value) {
                        return
                    }
                    entityData.addProperty("armor", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.ARMOR_TOUGHNESS)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.ARMOR_TOUGHNESS)?.value) {
                        return
                    }
                    entityData.addProperty("armor_toughness", it)
                }
                entity.attributes.getInstance(SharedMonsterAttributes.LUCK)?.value?.let {
                    if (it != entity2.attributes.getInstance(SharedMonsterAttributes.LUCK)?.value) {
                        return
                    }
                    entityData.addProperty("luck", it)
                }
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
                entity = summonEntity(entityType)
            } catch (exception: Exception) {
                continue
            }
            val entityClass = entity::class.java

            val entityData = data[Registry.ENTITY_TYPE.getKey(entityType).toString()]!!.asJsonObject

            generateMetaDataForParents(entityClass, entityData, data)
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
            val entityClazzData = PixLyzer.ENTITY_META_DATA_MAPPING[correctClassName(clazz.simpleName)]?.asJsonObject ?: error(correctClassName(clazz.simpleName))
            val entityData = entityClazzData["data"].asJsonObject
            val realFieldName = entityData[field.name].asString
            json.addProperty(realFieldName, dataAccessor.id)
        }

        return json
    }

    private fun summonEntity(entityType: EntityType<*>): Entity {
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
