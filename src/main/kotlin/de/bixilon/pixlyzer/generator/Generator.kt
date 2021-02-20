package de.bixilon.pixlyzer.generator

import com.google.gson.JsonObject

abstract class Generator(
    val name: String,
    val fileName: String = name,
    val allowedFail: Boolean = false,
) {
    val entries
        get() = data.size()

    val data = JsonObject()

    abstract fun generate()
}
