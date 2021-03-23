package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.util.registry.Registry
import net.minecraft.world.poi.PointOfInterestType

object PointOfInterestGenerator : Generator(
    "points_of_interest"
) {
    override fun generate() {
        for (pointOfInterestType in Registry.POINT_OF_INTEREST_TYPE) {
            val resourceIdentifier = Registry.POINT_OF_INTEREST_TYPE.getId(pointOfInterestType)
            val pointOfInterestData = JsonObject()
            pointOfInterestData.addProperty("id", Registry.POINT_OF_INTEREST_TYPE.getRawId(pointOfInterestType))
            pointOfInterestData.addProperty("max_tickets", pointOfInterestType.ticketCount)
            pointOfInterestData.addProperty("valid_range", pointOfInterestType.method_21648())

            (POINT_OF_INTEREST_MATCHING_STATES_FIELD.get(pointOfInterestType) as Set<BlockState>).let {
                val states = JsonArray()
                for (state in it) {
                    states.add(Block.getRawIdFromState(state))
                }
                pointOfInterestData.add("matching_states", states)
            }

            data.add(resourceIdentifier.toString(), pointOfInterestData)
        }
    }

    private val POINT_OF_INTEREST_MATCHING_STATES_FIELD = PointOfInterestType::class.java.getDeclaredField("blockStates")

    init {
        POINT_OF_INTEREST_MATCHING_STATES_FIELD.isAccessible = true
    }
}
