package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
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
            val map: MutableMap<Int, Int> = mutableMapOf()
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.burnChances) {
                map[Registry.BLOCK.getRawId(block)] = chance
            }
            for ((blockId, chance) in map.toSortedMap()) {
                it.addProperty(blockId.toString(), chance)
            }
        }
        "fire_spread_chances".add {
            val map: MutableMap<Int, Int> = mutableMapOf()
            for ((block, chance) in Blocks.FIRE.nullCast<FireBlock>()!!.spreadChances) {
                map[Registry.BLOCK.getRawId(block)] = chance
            }
            for ((blockId, chance) in map.toSortedMap()) {
                it.addProperty(blockId.toString(), chance)
            }
        }
    }


    fun String.add(generator: (json: JsonObject) -> Unit) {
        val json = JsonObject()
        try {
            generator(json)
        } catch (exception: Throwable) {
            throw Exception("Misc generator failed in $this", exception)
        }
        data.add(this, json)
    }
}
