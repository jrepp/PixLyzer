package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.core.IdMap
import net.minecraft.world.level.biome.Biome

object BiomeIdMap : IdMap<Biome> {
    override fun iterator(): MutableIterator<Biome> {
        TODO("Not yet implemented")
    }

    override fun getId(p0: Biome?): Int {
        return 0
    }

    override fun byId(p0: Int): Biome? {
        return null
    }
}
