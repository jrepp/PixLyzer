package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.EntitySpawner
import de.bixilon.pixlyzer.PixLyzer
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player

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
                entity.attributes.getInstance(Attributes.MAX_HEALTH)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.MAX_HEALTH)?.value) {
                        return@let
                    }
                    entityData.addProperty("max_health", it)
                }
                entity.attributes.getInstance(Attributes.FOLLOW_RANGE)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.FOLLOW_RANGE)?.value) {
                        return@let
                    }
                    entityData.addProperty("follow_range", it)
                }
                entity.attributes.getInstance(Attributes.MOVEMENT_SPEED)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.MOVEMENT_SPEED)?.value) {
                        return@let
                    }
                    entityData.addProperty("movement_speed", it)
                }
                entity.attributes.getInstance(Attributes.FLYING_SPEED)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.FLYING_SPEED)?.value) {
                        return@let
                    }
                    entityData.addProperty("flying_speed", it)
                }
                entity.attributes.getInstance(Attributes.ATTACK_DAMAGE)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.ATTACK_DAMAGE)?.value) {
                        return@let
                    }
                    entityData.addProperty("attack_damage", it)
                }
                entity.attributes.getInstance(Attributes.ARMOR)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.ARMOR)?.value) {
                        return@let
                    }
                    entityData.addProperty("armor", it)
                }
                entity.attributes.getInstance(Attributes.ARMOR_TOUGHNESS)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.ARMOR_TOUGHNESS)?.value) {
                        return@let
                    }
                    entityData.addProperty("armor_toughness", it)
                }
                entity.attributes.getInstance(Attributes.LUCK)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.LUCK)?.value) {
                        return@let
                    }
                    entityData.addProperty("luck", it)
                }
                entity.attributes.getInstance(Attributes.SPAWN_REINFORCEMENTS_CHANCE)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.SPAWN_REINFORCEMENTS_CHANCE)?.value) {
                        return@let
                    }
                    entityData.addProperty("spawn_reinforcements_chance", it)
                }
                entity.attributes.getInstance(Attributes.JUMP_STRENGTH)?.value?.let {
                    if (it != entity2.attributes.getInstance(Attributes.JUMP_STRENGTH)?.value) {
                        return@let
                    }
                    entityData.addProperty("jump_strength", it)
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
        data[ResourceLocation("player").toString()]?.asJsonObject?.let {
            val playerClassName = Player::class.simpleName.toString()
            val player = data[playerClassName].asJsonObject
            for ((key, value) in player.entrySet()) {
                it.add(key, value)
            }
            it.addProperty("class", playerClassName)
            data.remove(playerClassName)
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
}
