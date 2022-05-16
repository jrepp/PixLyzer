package de.bixilon.pixlyzer

import de.bixilon.mbf.MBFBinaryWriter
import de.bixilon.mbf.MBFCompressionTypes
import de.bixilon.mbf.MBFData
import de.bixilon.mbf.MBFDataInfo
import de.bixilon.pixlyzer.generator.Generators
import de.bixilon.pixlyzer.util.Util
import net.minecraft.init.Bootstrap
import java.io.*
import java.util.*
import java.util.zip.GZIPOutputStream


object PixLyzer {
    private val startTime = System.currentTimeMillis()

    val ENTITY_DATA_MAPPING = Util.readJsonResource("entities_data_mappings.json")
    val IDENTIFIER_FIXES = Util.readJsonResource("identifier_fixes.json")

    @JvmStatic
    fun main(args: Array<String>) {
        println("Starting PixLyzer")

        if (args.size != 5) {
            error("Usage: java -cp minecraft,pixlyzer de.bixilon.pixlyzer.PixLyzer <Output directory> <Hash directory> <Json assets index> <MBF assets index> <Version id>")
        }

        val outputDirectory = File(args[0])
        outputDirectory.mkdirs()
        val hashDirectory = File(args[1])
        hashDirectory.mkdirs()
        val jsonAssetsIndex = File(args[2])
        val mbfAssetsIndex = File(args[3])
        val versionId = args[4]



        try {
            Class.forName("net.minecraft.init.Bootstrap")
        } catch (exception: ClassNotFoundException) {
            throw IllegalStateException("Can not find minecraft in the classpath. Please add it to the classpath and restart PixLyzer", exception)
        }


        println("Loading classes...")
        val classesLoadStartTime = System.currentTimeMillis()

        Bootstrap.register()


        println("Class loading done in ${System.currentTimeMillis() - classesLoadStartTime}ms")
        val all: MutableMap<String, Any> = mutableMapOf()
        for (generator in Generators.GENERATORS) {
            val startTime = System.currentTimeMillis()
            println("Starting ${generator.name}...")

                generator.generate()
            if (generator.entries == 0) {
                if (generator.allowEmpty) {
                    continue
                } else {
                    error("${generator.name} has 0 entries!")
                }
            } else {
                generator.test()
                println("Tests succeeded for ${generator.name}")
            }

            println("Saving to ${outputDirectory.absolutePath}/${generator.name}.json")

            writData("${outputDirectory.absolutePath}/${generator.name}", generator.data)
            all[generator.name] = generator.data


            println("Done generating ${generator.name} in ${System.currentTimeMillis() - startTime}ms, generated ${generator.entries} entries.")
        }
        println("Eventually writing all to file...")

        val tempFileOutputPath = System.getProperty("java.io.tmpdir") + "/" + UUID.randomUUID().toString()

        if (File(jsonAssetsIndex.absolutePath + ".json").exists()) {

            writData("${outputDirectory.absolutePath}/all", all)

            val jsonHash = Util.saveHashFile(all.toJsonString().byteInputStream(), tempFileOutputPath, GZIPOutputStream(FileOutputStream(tempFileOutputPath)), hashDirectory.absolutePath + "/\${shortHash}/\${hash}.gz")

            val assetsIndexJson = Util.readJsonFile(jsonAssetsIndex.absolutePath + ".json")

            assetsIndexJson[versionId] = jsonHash

            writData(jsonAssetsIndex.absolutePath, assetsIndexJson)
        } else {
            println("Can not find json index file! Not indexing it.")
        }

        if (File(mbfAssetsIndex.absolutePath + ".json").exists()) {
            val mbfStream = ByteArrayOutputStream()
            MBFBinaryWriter(mbfStream).writeMBF(MBFData(dataInfo = MBFDataInfo(compression = MBFCompressionTypes.ZSTD, preferVariableTypes = true, variableLengthPrefix = true, compressionLevel = 22), data = all))

            val mbfHash = Util.saveHashFile(ByteArrayInputStream(mbfStream.toByteArray()), tempFileOutputPath, FileOutputStream(tempFileOutputPath), hashDirectory.absolutePath + "/\${shortHash}/\${hash}.mbf")


            val assetsIndexData = Util.readJsonFile(mbfAssetsIndex.absolutePath + ".json")

            assetsIndexData[versionId] = mbfHash

            writData(mbfAssetsIndex.absolutePath, assetsIndexData)
        } else {
            println("Can not find mbf index file! Not indexing it.")
        }

        println("Done in ${System.currentTimeMillis() - startTime}ms")
    }

    fun Any.toJsonString(): String {
        return Util.MAPPER.writeValueAsString(this)
    }

    private fun writData(path: String, data: Any) {
        val file = File(path)
        file.parentFile.mkdirs()
        run {
            val fileWriter = FileWriter("$path.json")
            fileWriter.write(Util.MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(data))
            fileWriter.close()
        }
        run {
            val fileWriter = FileWriter("$path.min.json")
            fileWriter.write(Util.MAPPER.writeValueAsString(data))
            fileWriter.close()
        }

        ByteArrayOutputStream().let {
            MBFBinaryWriter(it).writeMBF(MBFData(dataInfo = MBFDataInfo(compression = MBFCompressionTypes.ZSTD, preferVariableTypes = true, variableLengthPrefix = true, compressionLevel = 22), data = data))
            val fileWriter = FileOutputStream("$path.mbf")
            fileWriter.write(it.toByteArray())
            fileWriter.close()
        }
    }


}
