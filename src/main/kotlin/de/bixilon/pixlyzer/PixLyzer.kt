package de.bixilon.pixlyzer

import com.google.gson.GsonBuilder
import de.bixilon.pixlyzer.generator.Generators
import de.bixilon.pixlyzer.util.Util
import net.minecraft.core.Registry
import java.io.File
import java.io.FileWriter


object PixLyzer {
    private val startTime = System.currentTimeMillis()

    val ENTITY_META_DATA_MAPPING = Util.readJsonResource("entities_metadata_mappings.json")


    private val GSON = GsonBuilder()
        .create()
    private val PRETTY_GSON = GsonBuilder()
        .setPrettyPrinting()
        .create()


    @JvmStatic
    fun main(args: Array<String>) {
        println("Starting PixLyzer")


        println("Loading classes...")
        val classesLoadStartTime = System.currentTimeMillis()

        Util.forceClassInit(Registry::class.java)

        println("Class loading done in ${System.currentTimeMillis() - classesLoadStartTime}ms")

        File("out/").mkdirs()

        for (generator in Generators.GENERATORS) {
            val startTime = System.currentTimeMillis()
            println("Starting ${generator.name}...")

            generator.generate()

            println("Saving to out/${generator.fileName}")

            val fileWriter = FileWriter("out/${generator.fileName}.json")
            fileWriter.write(PRETTY_GSON.toJson(generator.data))
            fileWriter.close()

            val minFileWriter = FileWriter("out/${generator.fileName}.min.json")
            minFileWriter.write(GSON.toJson(generator.data))
            minFileWriter.close()


            println("Done generating ${generator.name} in ${System.currentTimeMillis() - startTime}ms, generated ${generator.entries} entries.")
        }


        println("Generating entity data")

        //     for (entityType in Registry.ENTITY_TYPE) {
        //         val resourceIdentifier = Registry.ENTITY_TYPE.getKey(entityType)
        //         val entity = entityType.spawn(DummyLevel, null, null, BlockPos(0, 0, 0), MobSpawnType.COMMAND, true, true)
        //         if (entity is LivingEntity) {
        //             println("Max health($resourceIdentifier): " + entity.attributes.getInstance(SharedMonsterAttributes.MAX_HEALTH)?.value)
        //         } else {
        //             println(resourceIdentifier)
        //         }
        //     }

        println("Done in ${System.currentTimeMillis() - startTime}ms")
    }

}
