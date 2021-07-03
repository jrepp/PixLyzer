package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.registry.Registry

object VillagerTypeGenerator : Generator(
    "villager_types"
) {
    override fun generate() {
        for (villagerType in Registry.VILLAGER_TYPE) {
            val resourceLocation = Registry.VILLAGER_TYPE.getId(villagerType)
            val villagerTypeData = compound()
            villagerTypeData["id"] = Registry.VILLAGER_TYPE.getRawId(villagerType)

            data[resourceLocation.toString()] = villagerTypeData
        }
    }
}
