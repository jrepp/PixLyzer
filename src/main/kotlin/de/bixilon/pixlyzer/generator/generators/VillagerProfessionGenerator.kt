package de.bixilon.pixlyzer.generator.generators

import com.google.common.collect.ImmutableSet
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil.getField
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.block.Block
import net.minecraft.item.Item
import net.minecraft.sound.SoundEvent
import net.minecraft.util.registry.Registry
import net.minecraft.village.VillagerProfession

object VillagerProfessionGenerator : Generator(
    "villager_professions"
) {
    override fun generate() {
        for (villagerProfession in Registry.VILLAGER_PROFESSION) {
            val resourceLocation = Registry.VILLAGER_PROFESSION.getId(villagerProfession)
            val villagerProfessionData = compound()
            villagerProfessionData["id"] = Registry.VILLAGER_PROFESSION.getRawId(villagerProfession)

            PointOfInterestGenerator.POINT_OF_INTEREST_REGISTRY?.let {
                villagerProfessionData["work_station"] = it.getRawId(WORK_STATION_VILLAGER_PROFESSION_TYPE_FIELD!!.get(villagerProfession))
            }

            (GATHERABLE_ITEMS_FIELD?.get(villagerProfession) as ImmutableSet<Item>?)?.let {
                val requestedItems = mutableListOf<Int>()
                for (item in it) {
                    requestedItems.add(Registry.ITEM.getRawId(item))
                }

                if (requestedItems.size > 0) {
                    villagerProfessionData["requested_items"] = requestedItems.toSortedSet()
                }
            }

            (SECONDARY_JOB_SITES_FIELD?.get(villagerProfession) as ImmutableSet<Block>?)?.let {
                val blocks = mutableListOf<Int>()
                for (block in it) {
                    blocks.add(Registry.BLOCK.getRawId(block))
                }

                if (blocks.size > 0) {
                    villagerProfessionData["blocks"] = blocks.toSortedSet()
                }
            }

            (WORK_SOUND_PROFESSION?.get(villagerProfession) as SoundEvent?)?.let {
                villagerProfessionData["work_sound"] = Registry.SOUND_EVENT.getRawId(it)
            }

            data[resourceLocation.toString()] = villagerProfessionData
        }
    }

    private val WORK_SOUND_PROFESSION = getField(VillagerProfession::class.java, "workSound")


    private val WORK_STATION_VILLAGER_PROFESSION_TYPE_FIELD = getField(VillagerProfession::class.java, "workStation", "heldWorkstation")

    private val SECONDARY_JOB_SITES_FIELD = getField(VillagerProfession::class.java, "secondaryJobSites")
    private val GATHERABLE_ITEMS_FIELD = getField(VillagerProfession::class.java, "gatherableItems")
}
