package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.block.Block
import net.minecraft.block.BlockLiquid

object FluidGenerator : Generator(
    "fluids",
    allowEmpty = true,
) {
    val FLUIDS: MutableList<BlockLiquid> = mutableListOf()

    override fun generate() {
        for (fluid in FLUIDS) {
            val fluidData = compound()
            val resourceLocation = Block.REGISTRY.getNameForObject(fluid)


            fluid.defaultState

            data.put(resourceLocation.toString(), fluidData)
        }
    }
}
