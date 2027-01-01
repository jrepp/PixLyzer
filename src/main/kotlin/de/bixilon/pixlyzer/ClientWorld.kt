package de.bixilon.pixlyzer

import com.mojang.authlib.GameProfile
import de.bixilon.pixlyzer.Access.read
import de.bixilon.pixlyzer.Access.write
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.player.RemotePlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.util.RandomSource
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.level.border.WorldBorder
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.scores.Scoreboard
import org.objenesis.ObjenesisStd
import java.util.UUID

/** Blocks and entities need a level to be asked about. This one is never connected, drawn or ticked. */
object ClientWorld {
    private val OBJENESIS = ObjenesisStd()
    val LEVEL: ClientLevel = OBJENESIS.newInstance(ClientLevel::class.java)

    /** Their constructors need a running client or a second entity. */
    private val WITHOUT_CONSTRUCTOR = setOf(EntityType.LIGHTNING_BOLT, EntityType.FISHING_BOBBER, EntityType.ITEM_FRAME)

    init {
        val registries = GameRegistries.ALL
        val connection = OBJENESIS.newInstance(ClientPacketListener::class.java)
        LEVEL.write("random", RandomSource.create(0L))
        LEVEL.write("worldBorder", WorldBorder())
        LEVEL.write("levelData", ClientLevel.ClientLevelData(Difficulty.NORMAL, false, false).apply { setSpawn(BlockPos.ZERO, 0.0f) })
        VersionData.prepare(LEVEL, connection, Scoreboard())
        LEVEL.write("registryAccess", registries)
        LEVEL.write("dimension", Level.OVERWORLD)
        LEVEL.write("dimensionTypeRegistration", registries.registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(BuiltinDimensionTypes.OVERWORLD) as Holder<*>)
        LEVEL.write("connection", connection)
    }

    fun create(type: EntityType<*>): Entity {
        if (type == EntityType.PLAYER) return RemotePlayer(LEVEL, GameProfile(UUID(0L, 0L), "dummy"))
        if (type in WITHOUT_CONSTRUCTOR) return OBJENESIS.newInstance(type.baseClass())
        @Suppress("UNCHECKED_CAST")
        return type.read<EntityType.EntityFactory<Entity>>("factory").create(type as EntityType<Entity>, LEVEL) ?: error("Can not create $type")
    }

    private fun EntityType<*>.baseClass(): Class<out Entity> = when (this) {
        EntityType.LIGHTNING_BOLT -> net.minecraft.world.entity.LightningBolt::class.java
        EntityType.FISHING_BOBBER -> net.minecraft.world.entity.projectile.FishingHook::class.java
        EntityType.ITEM_FRAME -> net.minecraft.world.entity.decoration.ItemFrame::class.java
        else -> error("$this has a usable constructor")
    }
}
