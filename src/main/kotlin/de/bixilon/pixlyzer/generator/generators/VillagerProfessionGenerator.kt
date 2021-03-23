package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import net.minecraft.sound.SoundEvent
import net.minecraft.util.registry.Registry
import net.minecraft.village.VillagerProfession

object VillagerProfessionGenerator : Generator(
    "villager_professions"
) {
    override fun generate() {
        for (villagerProfession in Registry.VILLAGER_PROFESSION) {
            val resourceIdentifier = Registry.VILLAGER_PROFESSION.getId(villagerProfession)
            val villagerProfessionData = JsonObject()
            villagerProfessionData.addProperty("id", Registry.VILLAGER_PROFESSION.getRawId(villagerProfession))

            villagerProfessionData.addProperty("primary_point_of_interest", Registry.POINT_OF_INTEREST_TYPE.getRawId(villagerProfession.workStation))

            villagerProfession.gatherableItems.let {
                val requestedItems = JsonArray()
                for (item in it) {
                    requestedItems.add(Registry.ITEM.getRawId(item))
                }

                if (requestedItems.size() > 0) {
                    villagerProfessionData.add("requested_items", requestedItems)
                }
            }

            villagerProfession.secondaryJobSites.let {
                val blocks = JsonArray()
                for (block in it) {
                    blocks.add(Registry.BLOCK.getRawId(block))
                }

                if (blocks.size() > 0) {
                    villagerProfessionData.add("blocks", blocks)
                }
            }

            (WORK_SOUND_PROFESSION?.get(villagerProfession) as SoundEvent?)?.let {
                villagerProfessionData.addProperty("work_sound", Registry.SOUND_EVENT.getRawId(it))
            }

            data.add(resourceIdentifier.toString(), villagerProfessionData)
        }
    }

    val WORK_SOUND_PROFESSION = getField(VillagerProfession::class.java, "workSound")
}
