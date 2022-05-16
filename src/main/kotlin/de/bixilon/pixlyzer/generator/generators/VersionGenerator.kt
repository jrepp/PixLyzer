package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.realms.RealmsSharedConstants

object VersionGenerator : Generator(
    "version"
) {
    override fun generate() {
        data.put("id", RealmsSharedConstants.VERSION_STRING)
        data.put("name", RealmsSharedConstants.VERSION_STRING)
        data.put("stable", true)
        data.put("protocol_version", RealmsSharedConstants.NETWORK_PROTOCOL_VERSION)
    }
}
