package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.registry.Registry

object MenuTypeGenerator : Generator(
    "menu_types"
) {
    override fun generate() {
        for (menuType in Registry.CONTAINER) {
            val resourceIdentifier = Registry.CONTAINER.getId(menuType)
            val menuTypeData = JsonObject()
            menuTypeData.addProperty("id", Registry.CONTAINER.getRawId(menuType))

            //     val container = menuType.create(0, Inventory(DummyPlayer))

            //     if (container is ChestMenu) {
            //         menuTypeData.addProperty("row_count", container.rowCount)
            //     }

            //       menuTypeData.addProperty("class", container.javaClass.simpleName)

            data.add(resourceIdentifier.toString(), menuTypeData)
        }
    }
}
