package de.bixilon.pixlyzer.generator.generators

import de.bixilon.pixlyzer.generator.Generator
import de.bixilon.pixlyzer.util.Util.compound
import net.minecraft.util.SoundEvent

object SoundEventGenerator : Generator(
    "sound_events"
) {
    override fun generate() {
        for (soundEvent in SoundEvent.REGISTRY) {
            val resourceIdentifier = SoundEvent.REGISTRY.getNameForObject(soundEvent)
            val soundEventData = compound()
            soundEventData.put("id", SoundEvent.REGISTRY.getIDForObject(soundEvent))


            data.put(resourceIdentifier.toString(), soundEventData)
        }
    }
}
