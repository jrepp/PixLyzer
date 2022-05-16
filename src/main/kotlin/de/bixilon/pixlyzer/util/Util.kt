package de.bixilon.pixlyzer.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.type.MapType
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.minecraft.item.Item
import java.io.*
import java.security.MessageDigest

object Util {
    val MAPPER = ObjectMapper()
    val JSON_MAP_TYPE: MapType = MAPPER.typeFactory.constructMapType(HashMap::class.java, Any::class.java, Any::class.java)


    init {
        MAPPER.setDefaultPrettyPrinter(PrettyPrinter())
    }

    fun compound(vararg pairs: Pair<Any, Any>): MutableMap<Any, Any> {
        return mutableMapOf(*pairs)
    }

    inline fun <reified T> Any.nullCast(): T? {
        if (this is T) {
            return this
        }
        return null
    }

    fun Any?.asCompound(): MutableMap<Any, Any> {
        return this?.nullCast()!!
    }

    fun Any.toCompound(): MutableMap<Any, Any>? {
        return nullCast()
    }

    @Deprecated("", ReplaceWith("this.put(key, value)", "de.bixilon.pixlyzer.util.Util.addProperty"))
    fun MutableMap<Any, Any>.addProperty(key: String, value: Any) {
        this[key] = value
    }

    @Deprecated("", ReplaceWith("this.put(key, value)"))
    fun MutableMap<Any, Any>.add(key: String, value: Any) {
        put(key, value)
    }


    fun <T> forceClassInit(clazz: Class<T>) {
        try {
            Class.forName(clazz.name, true, clazz.classLoader)
        } catch (exception: ClassNotFoundException) {
            throw RuntimeException(exception)
        }
    }

    fun readJsonResource(path: String): MutableMap<String, Any> {
        return MAPPER.readValue(readReader(BufferedReader(InputStreamReader(Util::class.java.getResourceAsStream("/$path")!!))), JSON_MAP_TYPE)!!
    }

    fun readJsonFile(path: String): MutableMap<String, Any> {
        return MAPPER.readValue(readReader(BufferedReader(InputStreamReader(FileInputStream(path)))), JSON_MAP_TYPE)!!
    }

    fun byteArrayToHexString(byteArray: ByteArray): String {
        val result = StringBuilder()
        for (value in byteArray) {
            result.append(((value.toInt() and 0xff) + 0x100).toString(16).substring(1))
        }
        return result.toString()
    }

    private fun readReader(reader: BufferedReader): String {
        val stringBuilder = StringBuilder()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            stringBuilder.append(line)
            stringBuilder.append('\n')
        }
        stringBuilder.deleteCharAt(stringBuilder.length - 1)
        reader.close()
        return stringBuilder.toString()
    }


    fun saveHashFile(stream: InputStream, tempPath: String, outputStream: OutputStream, outputPath: String): String {
        val buffer = ByteArray(4096)
        var length: Int
        while (stream.read(buffer, 0, buffer.size).also { length = it } != -1) {
            outputStream.write(buffer, 0, length)
        }
        outputStream.close()


        val fileInputStream = FileInputStream(tempPath)

        val crypt = MessageDigest.getInstance("SHA-1")

        while (fileInputStream.read(buffer, 0, buffer.size).also { length = it } != -1) {
            crypt.update(buffer, 0, length)
        }
        fileInputStream.close()

        val hash: String = Util.byteArrayToHexString(crypt.digest())

        val outputFile = File(outputPath.replace("\${shortHash}", hash.substring(0, 2)).replace("\${hash}", hash))
        outputFile.parentFile.mkdirs()

        if (outputFile.exists()) {
            println("Hash file does already exist, skipping")
        } else {
            File(tempPath).renameTo(outputFile)
            println("Generated and saved hash file to ${outputFile.absolutePath}")
        }

        return hash
    }


    fun readJsonMinecraftResource(path: String): JsonObject {
        val inputStream = Item::class.java.getResourceAsStream("/$path") ?: throw FileNotFoundException("Can not find minecraft resource: $path")
        val reader = InputStreamReader(inputStream)
        val json: JsonObject = JsonParser().parse(reader).asJsonObject
        reader.close()
        return json
    }

    fun Any?.toInt(): Int {
        return when (this) {
            is Int -> this
            is Number -> this.toInt()
            is String -> Integer.valueOf(this)
            is Boolean -> if (this) 1 else 0
            else -> throw IllegalArgumentException("Unknown int value: $this")
        }
    }

    fun Any?.toBoolean(): Boolean {
        return when (this) {
            is Boolean -> this
            is Number -> this.toInt() == 0x01
            "true" -> true
            "false" -> false
            else -> throw IllegalArgumentException("Unknown boolean value: $this")
        }
    }

}
