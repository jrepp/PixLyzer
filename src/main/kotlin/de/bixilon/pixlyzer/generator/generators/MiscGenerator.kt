package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.nullCast
import net.minecraft.block.Blocks
import net.minecraft.block.FireBlock
import net.minecraft.block.entity.AbstractFurnaceBlockEntity
import net.minecraft.util.registry.Registry

object MiscGenerator : Generator(
    "misc"
) {

    private fun generateBurnChances() {
        "fire_burn_chances".add {
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.burnChances) {
                it[Registry.BLOCK.getRawId(block)] = chance
            }
        }
    }

    private fun generateSpreadChances() {
        "fire_spread_chances".add {
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.spreadChances) {
                it[Registry.BLOCK.getRawId(block)] = chance
            }
        }
    }

    private fun generateFuelTime() {
        "fuel_time".add {
            for ((block, fuelTime) in AbstractFurnaceBlockEntity.createFuelTimeMap()) {
                it[Registry.ITEM.getRawId(block)] = fuelTime
            }
        }
    }

    override fun generate() {
        generateBurnChances()
        generateSpreadChances()
        generateFuelTime()
    }


    fun String.add(generator: (json: MutableMap<Any, Any>) -> Unit) {
        val json: MutableMap<Any, Any> = mutableMapOf()
        try {
            generator(json)
        } catch (exception: Throwable) {
            throw Exception("Misc generator failed in $this", exception)
        }
        data[this] = json.toSortedMap { a, b ->
            if (a is Int && b is Int) {
                return@toSortedMap a - b
            }
            return@toSortedMap 0
        }
    }
}
