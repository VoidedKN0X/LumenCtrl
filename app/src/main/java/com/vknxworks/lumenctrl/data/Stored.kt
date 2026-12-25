package com.vknxworks.lumenctrl.data

import java.io.File
import java.io.IOException

/** [files] are there but can't be read, or not understood. That is never "nothing": they are not written over and not deleted. */
class UnreadableException(val files: List<File>, cause: Throwable? = null) :
    IOException("can't read ${files.joinToString { it.name }}", cause)

/** What [file] holds, or [none] when there is no such file. Tried twice, then [UnreadableException]. */
internal fun <T> readStored(file: File, none: T, parse: (String) -> T): T {
    var last: Exception? = null
    repeat(2) {
        if (!file.exists()) return none
        try { return parse(file.readText()) } catch (e: Exception) { last = e }
    }
    throw UnreadableException(listOf(file), last)
}

/** Replaces [file] in one step. */
internal fun writeStored(file: File, text: String) {
    val tmp = File(file.path + ".tmp")
    tmp.writeText(text)
    tmp.takePlaceOf(file)
}

private const val ASIDE = ".unreadable-"

/** "Start over": the file stays, under another name that nothing has yet. */
internal fun setAside(file: File) {
    if (!file.exists()) return
    var time = System.currentTimeMillis()
    while (File(file.path + ASIDE + time).exists()) time++
    file.takePlaceOf(File(file.path + ASIDE + time))
}

/** What was set aside of [file] before, oldest first. */
internal fun asidesOf(file: File): List<File> =
    file.parentFile?.listFiles { f -> f.name.startsWith(file.name + ASIDE) }.orEmpty().sortedBy { it.name }

internal fun isAside(name: String) = ASIDE in name

/**
 * A list kept in one file. Every change reads the file first, so a list that couldn't be read earlier is never replaced by
 * what the screen showed. What was set aside comes back as soon as it can be read: entries whose [key] is missing are added.
 */
internal class StoredList<T>(
    private val file: File,
    private val key: (T) -> Any,
    private val parse: (String) -> List<T>,
    private val write: (List<T>) -> String,
) {
    fun read(): List<T> = synchronized(StoredList) {
        var list = readStored(file, emptyList(), parse)
        for (aside in asidesOf(file)) {
            val old = runCatching { parse(aside.readText()) }.getOrNull() ?: continue
            val have = list.mapTo(HashSet(), key)
            val all = old.filter { key(it) !in have } + list
            if (all != list && runCatching { writeStored(file, write(all)) }.isFailure) continue
            list = all
            aside.delete()
        }
        list
    }

    fun change(f: (List<T>) -> List<T>): List<T> = synchronized(StoredList) { f(read()).also { writeStored(file, write(it)) } }

    /** One change at a time, whoever makes it. */
    private companion object
}
