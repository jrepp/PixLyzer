package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.registry.Registry

object SoundEventGenerator : Generator(
    "sound_events"
) {
    override fun generate() {
        for (soundEvent in Registry.SOUND_EVENT) {
            val resourceLocation = Registry.SOUND_EVENT.getId(soundEvent)
            val soundEventData = compound()
            soundEventData["id"] = Registry.SOUND_EVENT.getRawId(soundEvent)


            data[resourceLocation.toString()] = soundEventData
        }
    }
}
