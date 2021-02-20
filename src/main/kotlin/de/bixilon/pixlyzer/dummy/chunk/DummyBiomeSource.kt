package de.bixilon.pixlyzer.dummy.chunk

import net.minecraft.core.Registry
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.BiomeSource

object DummyBiomeSource : BiomeSource(mutableSetOf(Registry.BIOME.byId(0)!!)) {
    override fun getNoiseBiome(p0: Int, p1: Int, p2: Int): Biome {
        return Registry.BIOME.byId(0)!!
    }
}
