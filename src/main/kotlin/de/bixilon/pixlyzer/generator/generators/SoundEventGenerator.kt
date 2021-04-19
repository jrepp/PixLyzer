package de.bixilon.pixlyzer.generator.generators

import com.google.gson.JsonObject
import de.bixilon.pixlyzer.generator.Generator
import net.minecraft.util.SoundEvent

object SoundEventGenerator : Generator(
    "sound_events"
) {
    override fun generate() {
        for (soundEvent in SoundEvent.REGISTRY) {
            val resourceIdentifier = SoundEvent.REGISTRY.getNameForObject(soundEvent)
            val soundEventData = JsonObject()
            soundEventData.addProperty("id", SoundEvent.REGISTRY.getIDForObject(soundEvent))


            data.add(resourceIdentifier.toString(), soundEventData)
        }
    }
}
