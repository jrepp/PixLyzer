package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.block.Block
import net.minecraft.block.BlockLiquid
object FluidGenerator : Generator(
    "fluids"
) {
    val FLUIDS: MutableList<BlockLiquid> = mutableListOf()
    override fun generate() {
        for (fluid in FLUIDS) {
            val fluidData = JsonObject()
            val resourceLocation = Block.REGISTRY.getNameForObject(fluid)


            fluid.defaultState

            val render = JsonObject()

            when (resourceLocation.namespace) {
                "lava" -> {
                    render.addProperty("texture", "block/lava_still")
                }
                "flowing_lava" -> {
                    render.addProperty("texture", "block/lava_flow")
                }
                "water" -> {
                    render.addProperty("texture", "block/water_still")
                }
                "flowing_water" -> {
                    render.addProperty("texture", "block/water_flow")
                }
                else -> {
                    TODO("Unknown fluid: $fluid")
                }
            }

            if (render.size() > 0) {
                fluidData.add("render", render)
            }

            data.add(resourceLocation.toString(), fluidData)
        }
    }

}
