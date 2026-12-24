package com.vknxworks.lumenctrl.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files

class ReplaceTest {
    private lateinit var dir: File
    @Before fun make() { dir = Files.createTempDirectory("replace").toFile() }
    @After fun clean() { dir.setWritable(true); dir.deleteRecursively() }

    /** A file whose rename the storage refuses, like a card that went away for a moment. */
    private class Stuck(path: String) : File(path) { override fun renameTo(dest: File) = false }

    @Test fun aFailedRenameKeepsTheFileThatWasThere() {
        val f = File(dir, "a.json").apply { writeText("good") }
        val tmp = Stuck(f.path + ".tmp").apply { writeText("new") }
        assertTrue(runCatching { tmp.takePlaceOf(f) }.exceptionOrNull() is IOException)
        assertEquals("good", f.readText())
        assertEquals("new", tmp.readText())
    }

    @Test fun otherwiseTheNewOneIsThere() {
        val f = File(dir, "a.json").apply { writeText("good") }
        File(f.path + ".tmp").apply { writeText("new") }.takePlaceOf(f)
        assertEquals("new", f.readText())
        assertEquals(listOf("a.json"), dir.list()!!.toList())
    }

    @Test fun noOtherPlaceDeletesFirst() {
        val src = generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, "app/src/main/java") }.first { it.isDirectory }
        val bad = src.walk().filter { it.extension == "kt" && Regex("""renameTo\((\w+)\)\) \{\s*\1\.delete\(\)""").containsMatchIn(it.readText()) }.map { it.name }.toList()
        assertEquals(emptyList<String>(), bad)
    }
}
