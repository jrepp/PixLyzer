package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.nullCast
import net.minecraft.block.Blocks
import net.minecraft.block.FireBlock
import net.minecraft.util.registry.Registry

object MiscGenerator : Generator(
    "misc"
) {
    override fun generate() {
        "fire_burn_chances".add {
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.burnChances) {
                it[Registry.BLOCK.getRawId(block)] = chance
            }
        }
        "fire_spread_chances".add {
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.spreadChances) {
                it[Registry.BLOCK.getRawId(block)] = chance
            }
        }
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
