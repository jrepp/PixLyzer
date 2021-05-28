package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.EntitySpawner
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.entity.EntityType
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.entity.player.PlayerInventory
import net.minecraft.util.registry.Registry

object ContainerTypeGenerator : Generator(
    "container_types"
) {
    override fun generate() {
        for (containerType in CONTAINER_TYPE_REGISTRY) {
            val resourceLocation = CONTAINER_TYPE_REGISTRY.getId(containerType)!!
            val containerTypeData = JsonObject()
            containerTypeData.addProperty("id", CONTAINER_TYPE_REGISTRY.getRawId(containerType))

            // val container = containerType.factory.create(0, PLAYER_INVENTORY)

            // containerTypeData.addProperty("slots", container.slots.size): ToDo: Remove player inventory


            data.add(resourceLocation.toString(), containerTypeData)
        }
    }

    private val CONTAINER_TYPE_REGISTRY = getField(Registry::class.java, "SCREEN_HANDLER", "CONTAINER")!!.get(null) as Registry<Any>
    private val PLAYER_INVENTORY = PlayerInventory(EntitySpawner.summonEntity(EntityType.PLAYER) as PlayerEntity)
}
