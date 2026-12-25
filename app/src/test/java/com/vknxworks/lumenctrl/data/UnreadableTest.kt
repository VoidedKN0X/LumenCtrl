package com.vknxworks.lumenctrl.data

import android.content.ContextWrapper
import com.vknxworks.lumenctrl.model.Curves
import com.vknxworks.lumenctrl.model.EditParams
import com.vknxworks.lumenctrl.model.Param
import com.vknxworks.lumenctrl.model.Removal
import com.vknxworks.lumenctrl.model.UserPreset
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** What can't be read is never taken for "nothing" and then deleted or written over. */
class UnreadableTest {
    private lateinit var root: File
    private val library get() = File(root, "library")
    private val id = "0a1b2c3d-0000-4000-8000-000000000001"

    @Before fun setUp() { root = Files.createTempDirectory("lumen").toFile() }
    @After fun tearDown() { root.deleteRecursively() }

    private fun catalog() = Catalog(object : ContextWrapper(null) {
        override fun getFilesDir() = root
        override fun getCacheDir() = File(root, "cache").apply { mkdirs() }
    })

    private val whole = EditParams().with(Param.EXPOSURE, 0.5f).copy(removals = listOf(Removal("00000001", 0.25f, 0.25f, 0.5f, 0.5f)))

    /** A photo with an edit, a version, facts and the files that belong to the edit. */
    private fun library(c: Catalog): Catalog.Photo {
        File(library, "$id.img").writeText("photo")
        File(library, "$id.meta.json").writeText(PhotoMeta(name = "a.jpg", importedAt = 1, bytes = 5, rating = 4, flag = 1, albums = setOf("x")).toJson().toString())
        val photo = c.photo(id)
        runBlocking { c.saveParams(photo, whole); c.changeVersions(photo) { it + Version("one", 1, whole) }; c.createAlbum("Mine") }
        File(library, "$id.rm-00000001.png").writeText("patch")
        return photo
    }

    private fun damage(f: File) = f.readText().also { f.writeText(it.dropLast(3)) }
    private fun refused(block: suspend () -> Unit) = runBlocking { try { block(); false } catch (_: UnreadableException) { true } }
    private fun files() = root.walkTopDown().filter { it.isFile }.associate { it.name to it.readText() }

    @Test fun anEditThatCanNotBeReadIsNeverNoEdit() {
        val c = catalog()
        val photo = library(c)
        for (text in listOf("", "{", photo.sidecar.readText().dropLast(1), "\u0000\u0000\u0000")) {
            photo.sidecar.writeText(text)
            val before = files()
            assertTrue(refused { c.loadParams(photo) })
            assertTrue(refused { c.saveParams(photo, EditParams()) })
            assertTrue(refused { c.saveParams(photo, whole) })
            runBlocking { c.prune(photo) }
            assertEquals(before, files())
        }
    }

    @Test fun startingOverKeepsTheOldEditAndItComesBackAsAVersion() = runBlocking {
        val c = catalog()
        val photo = library(c)
        c.changeVersions(photo) { emptyList() }
        val text = damage(photo.sidecar)
        c.startOver(listOf(photo.sidecar))
        assertEquals(EditParams(), c.loadParams(photo))
        val other = EditParams().with(Param.CONTRAST, 0.3f)
        c.saveParams(photo, other)
        c.prune(photo)
        val aside = library.listFiles()!!.single { ".json.unreadable-" in it.name }
        assertEquals("nothing that may belong to it is deleted", "patch", File(library, "$id.rm-00000001.png").readText())
        assertEquals(emptyList<Version>(), c.versions(photo))
        aside.writeText(text)
        assertEquals(listOf(whole), c.versions(photo).map { it.params })
        assertEquals(other, c.loadParams(photo))
        assertFalse(aside.exists())
        c.prune(photo)
        assertTrue(File(library, "$id.rm-00000001.png").exists())
    }

    @Test fun aSecondStartOverNeverReplacesTheFirst() = runBlocking {
        val c = catalog()
        val photo = library(c)
        repeat(3) { photo.sidecar.writeText("broken $it"); c.startOver(listOf(photo.sidecar)) }
        assertEquals(setOf("broken 0", "broken 1", "broken 2"), asidesOf(photo.sidecar).map { it.readText() }.toSet())
    }

    @Test fun onlyWhatNothingUsesIsDeleted() = runBlocking {
        val c = catalog()
        val photo = library(c)
        File(library, "$id.rm-00000002.png").writeText("unused")
        c.saveParams(photo, EditParams())
        c.prune(photo) // the saved version still uses the first
        assertTrue(File(library, "$id.rm-00000001.png").exists())
        assertFalse(File(library, "$id.rm-00000002.png").exists())
        val versions = File(library, "$id.versions.json")
        val text = damage(versions)
        c.prune(photo)
        assertTrue(File(library, "$id.rm-00000001.png").exists())
        versions.writeText(text)
        c.changeVersions(photo) { emptyList() }
        c.prune(photo)
        assertFalse(File(library, "$id.rm-00000001.png").exists())
    }

    @Test fun versionsAndAlbumsAreNotWrittenOver() {
        val c = catalog()
        val photo = library(c)
        for ((file, change) in listOf<Pair<File, suspend () -> Unit>>(
            File(library, "$id.versions.json") to { c.changeVersions(photo) { it + Version("two", 2, whole) } },
            File(library, "albums.json") to { c.createAlbum("New") },
        )) {
            val good = damage(file)
            val before = files()
            assertTrue(refused(change))
            assertEquals(before, files())
            runBlocking { c.startOver(listOf(file)); change() }
            asidesOf(file).single().writeText(good)
        }
        runBlocking {
            assertEquals(listOf("one", "two"), c.versions(photo).map { it.name })
            assertEquals(setOf("Mine", "New"), c.albums().map { it.name }.toSet())
        }
        assertEquals(emptyList<String>(), files().keys.filter { isAside(it) })
    }

    @Test fun ratingsOfOnePhotoThatCanNotBeReadDoNotStopTheOthers() = runBlocking {
        library(catalog())
        val other = id.dropLast(1) + "2"
        File(library, "$other.img").writeText("photo 2")
        File(library, "$other.meta.json").writeText(PhotoMeta(name = "b.jpg", importedAt = 2, bytes = 7).toJson().toString())
        val meta = File(library, "$id.meta.json")
        val good = damage(meta)
        val c = catalog()
        assertTrue(c.photo(id).metaUnreadable)
        val before = meta.readText()
        assertTrue(refused { c.updateMeta(listOf(id, other)) { it.copy(rating = 2) } })
        assertEquals(before, meta.readText())
        assertEquals(2, c.photo(other).meta.rating)
        meta.renameTo(File(library, "$id.meta.json.unreadable-5"))
        meta.writeText(PhotoMeta(name = "Photo", importedAt = 1, bytes = 5, rating = 2).toJson().toString())
        File(library, "$id.meta.json.unreadable-5").writeText(good)
        val back = catalog().photos().single { it.id == id }.meta
        assertEquals(listOf("a.jpg", 2, 1, setOf("x")), listOf(back.name, back.rating, back.flag, back.albums))
        assertFalse(File(library, "$id.meta.json.unreadable-5").exists())
    }

    @Test fun ownPresetsThatCanNotBeReadAreNotWrittenOver() {
        val store = UserPresets(root)
        val mine = UserPreset(id = "0a1b2c3d-1", name = "Mine", values = emptyMap(), curves = Curves(), lut = null)
        store.change { it + mine }
        val good = damage(store.file)
        assertTrue(refused { store.change { it + mine.copy(id = "0a1b2c3d-2", name = "New") } })
        assertEquals(good.dropLast(3), store.file.readText())
        setAside(store.file)
        store.change { it + mine.copy(id = "0a1b2c3d-2", name = "New") }
        asidesOf(store.file).single().writeText(good)
        assertEquals(listOf("Mine", "New"), store.load().map { it.name })
    }

    @Test fun deletingAPhotoTakesWhatWasSetAsideAlong() = runBlocking {
        val c = catalog()
        val photo = library(c)
        c.startOver(listOf(photo.sidecar))
        c.delete(photo)
        assertEquals(emptyList<String>(), files().keys.filter { it.startsWith(id) })
    }

    @Test fun theLibraryFileHoldsAlbumsAndWhatWasSetAside() {
        assertTrue(LibraryArchive.LIBRARY_FILE.matches("$id.json.unreadable-1767000000000"))
        assertTrue(LibraryArchive.LIBRARY_FILE.matches("$id.versions.json"))
        assertFalse(LibraryArchive.LIBRARY_FILE.matches("$id.img.unreadable-1"))
        assertFalse(LibraryArchive.LIBRARY_FILE.matches("../$id.json"))
    }
}
