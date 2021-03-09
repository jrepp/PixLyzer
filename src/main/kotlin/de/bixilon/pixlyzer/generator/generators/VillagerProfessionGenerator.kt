package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.core.Registry
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.npc.VillagerProfession

object VillagerProfessionGenerator : Generator(
    "villager_professions"
) {
    override fun generate() {
        for (villagerProfession in Registry.VILLAGER_PROFESSION) {
            val resourceIdentifier = Registry.VILLAGER_PROFESSION.getKey(villagerProfession)
            val villagerProfessionData = JsonObject()
            villagerProfessionData.addProperty("id", Registry.VILLAGER_PROFESSION.getId(villagerProfession))

            villagerProfessionData.addProperty("primary_point_of_interest", Registry.POINT_OF_INTEREST_TYPE.getId(villagerProfession.jobPoiType))

            villagerProfession.requestedItems.let {
                val requestedItems = JsonArray()
                for (item in it) {
                    requestedItems.add(Registry.ITEM.getId(item))
                }

                if (requestedItems.size() > 0) {
                    villagerProfessionData.add("requested_items", requestedItems)
                }
            }

            villagerProfession.secondaryPoi.let {
                val blocks = JsonArray()
                for (block in it) {
                    blocks.add(Registry.BLOCK.getId(block))
                }

                if (blocks.size() > 0) {
                    villagerProfessionData.add("blocks", blocks)
                }
            }

            (WORK_SOUND_PROFESSION?.get(villagerProfession) as SoundEvent?)?.let {
                villagerProfessionData.addProperty("work_sound", Registry.SOUND_EVENT.getId(it))
            }

            data.add(resourceIdentifier.toString(), villagerProfessionData)
        }
    }

    val WORK_SOUND_PROFESSION = getField(VillagerProfession::class.java, "workSound")
}
