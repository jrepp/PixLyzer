package de.bixilon.pixlyzer.generator

import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.statics
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.level.block.SoundType

object SoundGroups {
    private val groups = SoundType::class.java.statics(SoundType::class.java)
    private val ids = groups.withIndex().associate { (index, group) -> group.second to index }

    fun id(type: SoundType): Int = ids.getValue(type)

    fun generate(): Data {
        val output = data()
        for ((index, group) in groups.withIndex()) {
            val (name, type) = group
            type as SoundType
            val entry = data("name" to name.lowercase())
            if (type.volume != 1.0f) entry["sound_type_volume"] = type.volume
            if (type.pitch != 1.0f) entry["sound_type_pitch"] = type.pitch
            for (sound in listOf("break", "step", "place", "hit", "fall")) {
                entry["${sound}_sound_type"] = BuiltInRegistries.SOUND_EVENT.getId(type.read<SoundEvent>("${sound}Sound"))
            }
            output[index] = entry
        }
        return output
    }
}
