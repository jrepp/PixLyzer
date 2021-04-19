package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util

object BlockGenerator : Generator(
    "blocks"
) {
    val FLATTENING_DATA_FIXER = Util.readJsonFile("fixer.json.min")

    override fun generate() {

    }
}
