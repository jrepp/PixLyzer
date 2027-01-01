package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.statics
import de.bixilon.pixlyzer.ClientWorld
import de.bixilon.pixlyzer.Names
import de.bixilon.pixlyzer.VersionData
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player

object EntityGenerator {
    /** Names of the format that differ from Mojang's. */
    private val DATA_TYPES = mapOf(
        "INT" to "INTEGER",
        "COMPONENT" to "TEXT_COMPONENT",
        "OPTIONAL_COMPONENT" to "OPTIONAL_TEXT_COMPONENT",
        "ROTATIONS" to "ROTATION",
        "BLOCK_POS" to "VEC3I",
        "OPTIONAL_BLOCK_POS" to "OPTIONAL_VEC3I",
        "COMPOUND_TAG" to "NBT",
        "OPTIONAL_UNSIGNED_INT" to "OPTIONAL_INTEGER",
        "OPTIONAL_GLOBAL_POS" to "OPTIONAL_GLOBAL_POSITION",
        "PAINTING_VARIANT" to "MOTIF",
        "VECTOR3" to "VEC3F",
        "QUATERNION" to "QUATERNIONF",
    )

    fun dataTypes(): Data = EntityDataSerializers::class.java.statics(EntityDataSerializer::class.java)
        .associate { (name, serializer) -> EntityDataSerializers.getSerializedId(serializer as EntityDataSerializer<*>) to (DATA_TYPES[name] ?: name) }
        .toSortedMap().toMap(data())

    fun generate(): Data {
        val classes: MutableMap<Class<*>, String> = mutableMapOf()
        val output = BuiltInRegistries.ENTITY_TYPE.generate { type ->
            this["translation_key"] = type.descriptionId
            this["serializable"] = type.canSerialize()
            this["summonable"] = type.canSummon()
            this["is_fire_immune"] = type.fireImmune()
            this["loot_table"] = VersionData.lootTable(type)
            this["width"] = type.dimensions.read<Float>("width")
            this["height"] = type.dimensions.read<Float>("height")
            this["size_fixed"] = type.dimensions.read<Boolean>("fixed")

            val entity = ClientWorld.create(type)
            attributes(entity, ClientWorld.create(type)).let { if (it.isNotEmpty()) this["attributes"] = it }

            val clazz = type.clazz(entity)
            classes[clazz] = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()
            this["class"] = Names.of(clazz)
        }
        for (type in BuiltInRegistries.ENTITY_TYPE) {
            @Suppress("UNCHECKED_CAST")
            inherit(type.clazz(ClientWorld.create(type)), output[BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()] as Data, classes, output)
        }
        return output
    }

    /** The client has its own player classes. The data describes what all players share. */
    private fun EntityType<*>.clazz(entity: Entity): Class<*> = if (this == EntityType.PLAYER) Player::class.java else entity::class.java

    private fun attributes(first: Entity, second: Entity): Data {
        val output = data()
        if (first !is LivingEntity || second !is LivingEntity) return output
        for ((key, value) in VersionData.attributes(first)) {
            // Horses, for example, roll some of their attributes.
            if (VersionData.attributes(second)[key] == value) output[key] = value
        }
        return output
    }

    private fun inherit(type: Class<*>, entry: Data, classes: Map<Class<*>, String>, output: Data) {
        if ("parent" in entry || type == Entity::class.java && "meta" in entry) return

        val meta = type.statics(EntityDataAccessor::class.java)
            .associateTo(data()) { (field, accessor) -> Names.entityData(type, field) to VersionData.accessorId(accessor as EntityDataAccessor<*>) }
        if (meta.isNotEmpty()) entry["meta"] = meta

        val parent = type.superclass
        if (parent == Any::class.java) return
        entry["parent"] = Names.of(parent)
        @Suppress("UNCHECKED_CAST")
        inherit(parent, output.getOrPut(classes[parent] ?: Names.of(parent)) { data() } as Data, classes, output)
    }
}
