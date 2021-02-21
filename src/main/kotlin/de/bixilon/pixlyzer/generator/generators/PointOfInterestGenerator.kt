package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

object PointOfInterestGenerator : Generator(
    "points_of_interest"
) {
    override fun generate() {
        for (pointOfInterestType in Registry.POINT_OF_INTEREST_TYPE) {
            val resourceIdentifier = Registry.POINT_OF_INTEREST_TYPE.getKey(pointOfInterestType)
            val pointOfInterestData = JsonObject()
            pointOfInterestData.addProperty("id", Registry.POINT_OF_INTEREST_TYPE.getId(pointOfInterestType))
            pointOfInterestData.addProperty("max_tickets", pointOfInterestType.maxTickets)
            pointOfInterestData.addProperty("valid_range", pointOfInterestType.validRange)

            (POINT_OF_INTEREST_MATCHING_STATES_FIELD.get(pointOfInterestType) as Set<BlockState>).let {
                val states = JsonArray()
                for (state in it) {
                    states.add(Block.getId(state))
                }
                pointOfInterestData.add("matching_states", states)
            }

            data.add(resourceIdentifier.toString(), pointOfInterestData)
        }
    }

    private val POINT_OF_INTEREST_MATCHING_STATES_FIELD = PoiType::class.java.getDeclaredField("matchingStates")

    init {
        POINT_OF_INTEREST_MATCHING_STATES_FIELD.isAccessible = true
    }
}
