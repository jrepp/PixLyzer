package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.realms.RealmsSharedConstants

object VersionGenerator : Generator(
    "version"
) {
    override fun generate() {
        data.addProperty("id", RealmsSharedConstants.VERSION_STRING)
        data.addProperty("name", RealmsSharedConstants.VERSION_STRING)
        data.addProperty("stable", true)
        data.addProperty("protocol_version", RealmsSharedConstants.NETWORK_PROTOCOL_VERSION)
    }
}
