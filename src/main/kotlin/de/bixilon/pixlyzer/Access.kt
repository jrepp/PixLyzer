package de.bixilon.pixlyzer

import java.lang.reflect.Field
import java.lang.reflect.Modifier

/** Reads and writes private members by their Mojang name. A missing member is an error, never a silent gap in the data. */
object Access {
    private fun find(type: Class<*>, name: String): Field {
        var current: Class<*>? = type
        while (current != null) {
            current.declaredFields.find { it.name == name }?.let { it.isAccessible = true; return it }
            current = current.superclass
        }
        error("${type.name} has no field $name")
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> Any.read(name: String): T = find(this::class.java, name).get(this) as T

    @Suppress("UNCHECKED_CAST")
    fun <T> Class<*>.readStatic(name: String): T = find(this, name).get(null) as T

    fun Any.write(name: String, value: Any?) = find(this::class.java, name).set(this, value)

    @Suppress("UNCHECKED_CAST")
    fun <T> Any.call(name: String): T {
        var current: Class<*>? = this::class.java
        while (current != null) {
            current.declaredMethods.find { it.name == name && it.parameterCount == 0 }?.let { it.isAccessible = true; return it.invoke(this) as T }
            current = current.superclass
        }
        error("${this::class.java.name} has no method $name")
    }

    /** The static fields of exactly this class, in the order they are declared. */
    fun Class<*>.statics(type: Class<*>): List<Pair<String, Any>> = declaredFields
        .filter { Modifier.isStatic(it.modifiers) && type.isAssignableFrom(it.type) }
        .map { it.isAccessible = true; it.name to it.get(null) }
}
