package de.bixilon.pixlyzer.util

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.InputStreamReader

object Util {
    fun <T> forceClassInit(clazz: Class<T>) {
        try {
            Class.forName(clazz.name, true, clazz.classLoader)
        } catch (exception: ClassNotFoundException) {
            throw RuntimeException(exception)
        }
    }

    fun readJsonResource(path: String): JsonObject {
        val reader = InputStreamReader(Util::class.java.getResourceAsStream("/$path"))
        val json: JsonObject = JsonParser().parse(reader).asJsonObject
        reader.close()
        return json
    }

}
