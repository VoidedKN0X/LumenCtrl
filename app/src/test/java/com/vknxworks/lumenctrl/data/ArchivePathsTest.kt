package com.vknxworks.lumenctrl.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** A library archive can only ever write plain files directly inside the folder they are meant for. */
class ArchivePathsTest {
    private lateinit var root: File
    private lateinit var stage: File

    @Before fun setUp() {
        root = Files.createTempDirectory("lumen-archive").toFile()
        stage = File(root, "staging/library").apply { mkdirs() }
    }

    @After fun tearDown() {
        root.deleteRecursively()
    }

    private fun refused(name: String) {
        try {
            val f = ArchivePaths.childOf(stage, name)
            fail("\"$name\" was accepted as $f")
        } catch (_: ArchivePaths.OutsideFolder) {
        }
    }

    @Test fun aPlainNameStaysInTheFolder() {
        val id = "0123abcd-0123-4abc-8def-0123456789ab"
        for (name in listOf("$id.img", "$id.meta.json", "${id}_thumb.jpg", "a b.txt", "..hidden", "x..y")) {
            val f = ArchivePaths.childOf(stage, name)
            assertEquals(stage.canonicalFile, f.parentFile)
            assertEquals(name, f.name)
        }
    }

    @Test fun namesThatLeaveTheFolderAreRefused() {
        for (name in listOf(
            "", ".", "..", "../evil.img", "../../evil.img", "..\\evil.img", "sub/evil.img", "/etc/passwd", "/data/data/x/files/evil",
            "a/../../evil", "./evil.img", "evil.img/", "evil\u0000.img", "C:\\evil.img",
        )) refused(name)
        // Nothing was created anywhere by asking.
        assertTrue(stage.listFiles().orEmpty().isEmpty())
        assertFalse(File(root, "evil.img").exists())
        assertFalse(File(root, "staging/evil.img").exists())
    }

    @Test fun aLinkInTheFolderCannotLeadOut() {
        val outside = File(root, "outside").apply { mkdirs() }
        val secret = File(outside, "secret.txt").apply { writeText("x") }
        // A link named like a library file that points at a file elsewhere: writing "through" it is refused.
        val link = File(stage, "link.img")
        try {
            Files.createSymbolicLink(link.toPath(), secret.toPath())
        } catch (e: Exception) {
            return // no links on this file system: nothing to test
        }
        refused("link.img")
        assertEquals("x", secret.readText())
    }

    @Test fun theFolderItselfMayBeReachedThroughALink() {
        // Android's own data folder is a link on some phones (/data/user/0 → /data/data): that must keep working.
        val alias = File(root, "alias")
        try {
            Files.createSymbolicLink(alias.toPath(), stage.toPath())
        } catch (e: Exception) {
            return
        }
        val f = ArchivePaths.childOf(alias, "photo.img")
        assertEquals(stage.canonicalFile, f.parentFile)
    }

    /** The import writes every entry through the check: no entry name is joined to a folder any other way. */
    @Test fun theImportUsesTheCheckForEveryFileItWrites() {
        val src = File("src/main/java/com/vknxworks/lumenctrl/data/LibraryArchive.kt").readText()
        val import = src.substringAfter("fun import(").substringBefore("private fun existingIds")
        assertEquals(2, Regex("""copyLimited\(input, ArchivePaths\.childOf\(""").findAll(import).count())
        assertEquals(2, Regex("""copyLimited\(""").findAll(import).count())
        // No staged file is named by joining an entry's name to a folder directly.
        assertFalse(import.contains("File(libStage, file)") || import.contains("File(lutStage, \"\$id"))
        assertTrue(import.contains("ArchivePaths.childOf(libDir, f.name)"))
    }
}
