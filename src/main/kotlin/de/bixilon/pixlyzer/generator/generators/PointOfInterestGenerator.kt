package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.ReflectionUtil
import net.minecraft.block.Block
import net.minecraft.block.BlockState
import net.minecraft.util.registry.Registry
import net.minecraft.world.poi.PointOfInterestType
import java.lang.reflect.Method

object PointOfInterestGenerator : Generator(
    "points_of_interest"
) {
    override fun generate() {
        if (POINT_OF_INTEREST_REGISTRY == null) {
            throw IllegalArgumentException("Not available in this version yet!")
        }

        for (pointOfInterestType in Registry.POINT_OF_INTEREST_TYPE) {
            val resourceIdentifier = Registry.POINT_OF_INTEREST_TYPE.getId(pointOfInterestType)
            val pointOfInterestData = JsonObject()
            pointOfInterestData.addProperty("id", Registry.POINT_OF_INTEREST_TYPE.getRawId(pointOfInterestType))
            pointOfInterestData.addProperty("ticket_count", pointOfInterestType.ticketCount)
            SEARCH_DISTANCE_METHOD?.invoke(pointOfInterestType)?.let {
                pointOfInterestData.addProperty("search_distance", it as Int)
            }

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

    val POINT_OF_INTEREST_REGISTRY = ReflectionUtil.getField(Registry::class.java, "POINT_OF_INTEREST_TYPE")?.get(null) as Registry<Any>?

    private val POINT_OF_INTEREST_MATCHING_STATES_FIELD = PointOfInterestType::class.java.getDeclaredField("blockStates")

    private val SEARCH_DISTANCE_METHOD: Method?

    init {
        POINT_OF_INTEREST_MATCHING_STATES_FIELD.isAccessible = true
        SEARCH_DISTANCE_METHOD = try {
            PointOfInterestType::class.java.getDeclaredMethod("method_21648")
        } catch (exception: Exception) {
            try {
                PointOfInterestType::class.java.getDeclaredMethod("getSearchDistance")
            } catch (exception: Exception) {
                null
            }
        }
    }
}
