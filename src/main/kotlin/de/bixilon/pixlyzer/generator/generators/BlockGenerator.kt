package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util

object BlockGenerator : Generator(
    "blocks"
) {
    val FLATTENING_DATA_FIXER = Util.readJsonResource("block_data_fixer.min.json")

    override fun generate() {

    }
}
