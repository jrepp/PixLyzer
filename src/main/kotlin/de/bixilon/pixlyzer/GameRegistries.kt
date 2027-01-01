package de.bixilon.pixlyzer

import net.minecraft.core.RegistryAccess
import net.minecraft.resources.RegistryDataLoader
import net.minecraft.server.RegistryLayer
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.repository.ServerPacksSource
import net.minecraft.server.packs.resources.MultiPackResourceManager

object GameRegistries {
    /** Loaded from the vanilla data pack like a server does, so the ids are those of a vanilla server. */
    val ALL: RegistryAccess = run {
        val layers = RegistryLayer.createRegistryAccess()
        val resources = MultiPackResourceManager(PackType.SERVER_DATA, listOf(ServerPacksSource.createVanillaPackSource()))
        val loaded = RegistryDataLoader.load(resources, layers.getAccessForLoading(RegistryLayer.WORLDGEN), RegistryDataLoader.WORLDGEN_REGISTRIES)
        layers.replaceFrom(RegistryLayer.WORLDGEN, loaded).compositeAccess()
    }
}
