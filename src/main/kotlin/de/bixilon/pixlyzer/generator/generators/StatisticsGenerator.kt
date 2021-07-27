package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.stat.Stat
import net.minecraft.stat.StatFormatter
import net.minecraft.util.registry.Registry

object StatisticsGenerator : Generator(
    "statistics"
) {
    override fun generate() {
        for (statistic in Registry.STAT_TYPE) {
            val resourceLocation = Registry.STAT_TYPE.getId(statistic)
            val statisticData = compound()
            statisticData["id"] = Registry.STAT_TYPE.getRawId(statistic)

            statisticData["translation_id"] = statistic.getTranslationKey()

            statisticData["unit"] = when (statistic.registry) {
                Registry.BLOCK -> "block"
                Registry.ITEM -> "item"
                Registry.ENTITY_TYPE -> "entity_type"
                Registry.CUSTOM_STAT -> "custom"
                StatFormatter.DECIMAL_FORMAT -> "decimal_format"
                StatFormatter.DEFAULT -> "default"
                StatFormatter.DIVIDE_BY_TEN -> "divide_by_ten"
                StatFormatter.DISTANCE -> "distance"
                StatFormatter.TIME -> "time"
                else -> TODO("Can not find unit ${statistic.registry}")
            }

            val sortedStatistics: MutableSet<String> = mutableSetOf()
            for (subStatistic in statistic) {
                val key = when (subStatistic) {
                    is Stat -> subStatistic.name
                    else -> subStatistic.toString()
                }
                sortedStatistics.add(key)
            }

            if (sortedStatistics.size > 0) {
                statisticData["sub_statistics"] = sortedStatistics.toSortedSet()
            }

            data[resourceLocation.toString()] = statisticData
        }
    }
}
