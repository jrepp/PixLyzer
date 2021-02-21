package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.dummy.DummyPlayer
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.core.Registry
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.ChestMenu

object MenuTypeGenerator : Generator(
    "menu_types"
) {
    override fun generate() {
        for (menuType in Registry.MENU) {
            val resourceIdentifier = Registry.MENU.getKey(menuType)
            val menuTypeData = JsonObject()
            menuTypeData.addProperty("id", Registry.MENU.getId(menuType))

            val container = menuType.create(0, Inventory(DummyPlayer))

            if (container is ChestMenu) {
                menuTypeData.addProperty("row_count", container.rowCount)
            }

            menuTypeData.addProperty("class", container.javaClass.simpleName)

            data.add(resourceIdentifier.toString(), menuTypeData)
        }
    }
}
