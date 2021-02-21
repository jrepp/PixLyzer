package de.bixilon.pixlyzer.generator

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.core.Registry
import net.minecraft.stats.Stat
import net.minecraft.stats.StatFormatter

object StatisticsGenerator : Generator(
    "statistics"
) {
    override fun generate() {
        for (statistic in Registry.STAT_TYPE) {
            val resourceIdentifier = Registry.STAT_TYPE.getKey(statistic)
            val statisticData = JsonObject()
            statisticData.addProperty("id", Registry.STAT_TYPE.getId(statistic))

            statisticData.addProperty("translation_id", statistic.translationKey)

            statisticData.addProperty("unit", when (statistic.registry) {
                Registry.BIOME -> "biome"
                Registry.BLOCK -> "block"
                Registry.ITEM -> "item"
                Registry.ENTITY_TYPE -> "entity_type"
                Registry.CUSTOM_STAT -> "custom"
                StatFormatter.DECIMAL_FORMAT -> "decimal_format"
                StatFormatter.DEFAULT -> "default"
                StatFormatter.DIVIDE_BY_TEN -> "divide_by_ten"
                StatFormatter.DISTANCE -> "distance"
                StatFormatter.TIME -> "time"
                else -> "other"
            })

            val subStatistics = JsonArray()
            for (subStatistic in statistic) {
                val key = when (subStatistic) {
                    is Stat -> subStatistic.name
                    else -> subStatistic.toString()
                }
                subStatistics.add(key)
            }
            if (subStatistics.size() > 0) {
                statisticData.add("sub_statistics", subStatistics)
            }

            data.add(resourceIdentifier.toString(), statisticData)
        }
    }
}
