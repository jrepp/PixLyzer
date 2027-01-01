package de.bixilon.pixlyzer

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import de.bixilon.mbf.MBFBinaryWriter
import de.bixilon.mbf.MBFCompressionTypes
import de.bixilon.mbf.MBFData
import de.bixilon.mbf.MBFDataInfo
import de.bixilon.pixlyzer.generator.Generators
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import kotlin.system.exitProcess

object PixLyzer {
    private val MAPPER = ObjectMapper()

    @JvmStatic
    fun main(args: Array<String>) {
        val store = File(args.singleOrNull() ?: error("Usage: pixlyzer <data directory>"))

        SharedConstants.tryDetectVersion()
        Bootstrap.bootStrap()
        val version = SharedConstants.getCurrentVersion().name
        val output = store.resolve("json/$version")
        output.deleteRecursively() // a topic that a generator no longer writes must not stay behind

        val all: MutableMap<String, Any> = linkedMapOf()
        for ((name, generate) in Generators.ALL) {
            val data = generate()
            if (data.isEmpty()) continue
            all[name] = data
            val file = output.resolve("$name.json")
            file.parentFile.mkdirs()
            MAPPER.writer().with(SerializationFeature.INDENT_OUTPUT).writeValue(file, data)
            println("$name: ${data.size}")
        }
        if (Names.missing.isNotEmpty()) {
            println("Entity data without a name in names.json: ${Names.missing}")
        }

        val bytes = ByteArrayOutputStream()
        val info = MBFDataInfo(compression = MBFCompressionTypes.ZSTD, preferVariableTypes = true, variableLengthPrefix = true, compressionLevel = 22)
        MBFBinaryWriter(bytes).writeMBF(MBFData(dataInfo = info, data = all))
        val hash = MessageDigest.getInstance("SHA-1").digest(bytes.toByteArray()).joinToString("") { "%02x".format(it) }
        val file = store.resolve("hash/${hash.take(2)}/$hash.mbf")
        file.parentFile.mkdirs()
        file.writeBytes(bytes.toByteArray())
        println("Wrote $file")

        val index = store.resolve("index.json")
        val versions = sortedMapOf<String, String>()
        if (index.exists()) MAPPER.readTree(index).properties().forEach { versions[it.key] = it.value.asText() }
        versions[version] = hash
        MAPPER.writer().with(SerializationFeature.INDENT_OUTPUT).writeValue(index, versions)
        println("$version is $hash")

        exitProcess(0) // Minecraft leaves worker threads behind
    }
}
