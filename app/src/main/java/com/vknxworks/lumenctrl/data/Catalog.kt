package com.vknxworks.lumenctrl.data

import com.vknxworks.lumenctrl.R
import com.vknxworks.lumenctrl.tr
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import com.vknxworks.lumenctrl.model.EditParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

/** Facts read at import plus library state (rating, flag, albums). */
data class PhotoMeta(
    val name: String = "",
    val importedAt: Long = 0,
    val takenAt: Long? = null,
    val camera: String? = null,
    val lens: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val bytes: Long = 0,
    val iso: String? = null,
    val shutter: String? = null,
    val aperture: String? = null,
    val focal: String? = null,
    val rating: Int = 0,
    /** 1 = pick, -1 = reject, 0 = none. */
    val flag: Int = 0,
    val albums: Set<String> = emptySet(),
    /** Videos only. */
    val durationMs: Long = 0,
    val hasAudio: Boolean = false,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("name", name); put("importedAt", importedAt); put("takenAt", takenAt ?: JSONObject.NULL)
        put("camera", camera ?: JSONObject.NULL); put("lens", lens ?: JSONObject.NULL)
        put("width", width); put("height", height); put("bytes", bytes)
        put("iso", iso ?: JSONObject.NULL); put("shutter", shutter ?: JSONObject.NULL)
        put("aperture", aperture ?: JSONObject.NULL); put("focal", focal ?: JSONObject.NULL)
        put("rating", rating); put("flag", flag); put("albums", JSONArray(albums.toList()))
        put("durationMs", durationMs); put("hasAudio", hasAudio)
    }

    /** Text the library search matches against. */
    val searchText: String get() = listOfNotNull(name, camera, lens, takenAt?.let { DATE.format(it) }).joinToString(" ").lowercase()

    companion object {
        val DATE = SimpleDateFormat("yyyy-MM-dd MMMM yyyy", Locale.getDefault())
        private fun JSONObject.str(k: String) = if (isNull(k)) null else optString(k).ifBlank { null }
        fun fromJson(o: JSONObject) = PhotoMeta(
            o.optString("name"), o.optLong("importedAt"), if (o.isNull("takenAt")) null else o.optLong("takenAt"),
            o.str("camera"), o.str("lens"), o.optInt("width"), o.optInt("height"), o.optLong("bytes"),
            o.str("iso"), o.str("shutter"), o.str("aperture"), o.str("focal"),
            o.optInt("rating").coerceIn(0, 5), o.optInt("flag").coerceIn(-1, 1),
            o.optJSONArray("albums")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() }.orEmpty(),
            o.optLong("durationMs", 0), o.optBoolean("hasAudio", false),
        )
    }
}

data class Album(val id: String, val name: String)

data class Version(val name: String, val createdAt: Long, val params: EditParams)

/**
 * The photo catalog, all in app-private storage (no other app can read it,
 * and backups are disabled in the manifest). Per photo:
 *   <id>.img           untouched original bytes
 *   <id>.json          edit sidecar (absent = unedited)
 *   <id>.meta.json     PhotoMeta
 *   <id>.versions.json saved versions
 *   <id>_thumb.jpg     rendered thumbnail of the edit
 *   <any of these>.unreadable-<time>  set aside by "Start over", see [setAside]
 * Plus albums.json for the album list.
 */
class Catalog(private val context: Context) {
    private val dir = File(context.filesDir, "library").apply { mkdirs() }
    private val albumsFile = File(dir, "albums.json")
    /** Small copies of unedited photos for the library grid (cache only, see [ImageLoader.thumbDir]). */
    private val thumbDir = File(context.cacheDir, "thumbs").also { ImageLoader.thumbDir = it }

    init {
        // Imported LUTs live next to the library; every renderer looks them up by id.
        Luts.init(context.filesDir)
    }

    data class Photo(
        val id: String,
        val original: File,
        val sidecar: File,
        val thumb: File,
        val edited: Boolean,
        val meta: PhotoMeta,
        /** Its name, rating and albums are there but can't be read; [meta] is a stand-in that is never saved. */
        val metaUnreadable: Boolean = false,
    ) {
        /** Taken date when known, else import date (for sorting). */
        val sortTime: Long get() = meta.takenAt ?: meta.importedAt
        val isVideo: Boolean get() = original.name.endsWith(".vid")
    }

    private fun metaFile(id: String) = File(dir, "$id.meta.json")

    /**
     * The facts of each photo as last read from or written to its `.meta.json`, so listing the library after a change
     * doesn't open and parse one file per photo again. Every write of a meta file goes through [writeMeta], which
     * replaces the entry, and [delete] removes it; nothing else touches those files. Starts empty with the app.
     */
    private val metaCache = HashMap<String, PhotoMeta>()

    /** Held while a meta file is read into, written with or removed from [metaCache], so an older read can never replace a newer write. */
    private val metaLock = Any()
    private fun versionsFile(id: String) = File(dir, "$id.versions.json")

    /** Call off the main thread: reads the disk. */
    fun photo(id: String): Photo {
        val img = File(dir, "$id.vid").takeIf { it.exists() } ?: File(dir, "$id.img")
        val sidecar = File(dir, "$id.json")
        // Only a meta file that was read (or written) in full is remembered; a missing or damaged one is looked at again each time.
        val known = synchronized(metaLock) {
            metaCache[id]
                ?: metaFile(id).takeIf { it.exists() }
                    ?.let { runCatching { PhotoMeta.fromJson(JSONObject(it.readText())) }.getOrNull() }
                    ?.also { metaCache[id] = it }
        }
        val meta = known
            ?: PhotoMeta(name = tr(R.string.photo), importedAt = img.lastModified(), bytes = img.length())
        return Photo(id, img, sidecar, File(dir, "${id}_thumb.jpg"), sidecar.exists(), meta, metaUnreadable = known == null && metaFile(id).exists())
    }

    suspend fun photos(): List<Photo> = withContext(Dispatchers.IO) {
        dir.listFiles { f -> isAside(f.name) && f.name.contains(".meta.json") }?.forEach { bringBackMeta(it) }
        dir.listFiles { f -> f.name.endsWith(".img") || f.name.endsWith(".vid") }.orEmpty().map { photo(it.nameWithoutExtension) }
            .onEach { p -> if (!p.edited && p.thumb.exists()) p.thumb.delete() } // stale: edit was reset while the app was killed
            .also { list ->
                // Cached small copies of photos that are no longer in the library must not stay behind.
                val ids = list.mapTo(HashSet()) { it.id }
                thumbDir.listFiles()?.forEach { f -> if (f.name.substringBefore('_') !in ids) f.delete() }
            }
    }

    /** Returns the ids imported successfully. */
    suspend fun import(uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching {
                val id = UUID.randomUUID().toString()
                val tmp = File(dir, "$id.part")
                try {
                    context.contentResolver.openInputStream(uri)!!.use { input -> tmp.outputStream().use { input.copyTo(it) } }
                    val isImage = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        .also { BitmapFactory.decodeFile(tmp.path, it) }.outWidth > 0
                    val video = if (isImage) null else readVideoMeta(tmp, displayName(uri))
                    if (!isImage && video == null) error("Not an image or video")
                    val target = File(dir, if (isImage) "$id.img" else "$id.vid")
                    check(tmp.renameTo(target))
                    writeMeta(id, video ?: readMeta(target, displayName(uri)))
                    id
                } finally {
                    // A copy that failed part-way (stream error, full disk, revoked access) never stays behind.
                    if (tmp.exists()) tmp.delete()
                }
            }.getOrNull()
        }
    }

    /**
     * Moves a file already on this device (e.g. downloaded from a USB camera) into the
     * library. Returns null, and deletes the file, if Android can't decode it.
     */
    suspend fun importFile(file: File, name: String, takenAt: Long? = null): String? = withContext(Dispatchers.IO) {
        val ok = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            .also { BitmapFactory.decodeFile(file.path, it) }.outWidth > 0
        if (!ok) { file.delete(); return@withContext null }
        val id = UUID.randomUUID().toString()
        val target = File(dir, "$id.img")
        if (!file.renameTo(target)) { file.copyTo(target); file.delete() }
        val meta = readMeta(target, name)
        writeMeta(id, if (meta.takenAt == null && takenAt != null && takenAt > 0) meta.copy(takenAt = takenAt) else meta)
        id
    }

    /** Adds a rendered bitmap (e.g. a collage) to the library as a new original. */
    suspend fun importBitmap(bitmap: Bitmap, name: String): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val target = File(dir, "$id.img")
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        writeMeta(id, readMeta(target, name))
        id
    }

    private fun displayName(uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: tr(R.string.photo)

    private fun readMeta(file: File, name: String): PhotoMeta {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        val exif = runCatching { ExifInterface(file.path) }.getOrNull()
        val rotated = exif?.rotationDegrees?.let { it % 180 != 0 } == true
        fun tag(t: String) = exif?.getAttribute(t)?.trim()?.ifBlank { null }
        val make = tag(ExifInterface.TAG_MAKE)
        val model = tag(ExifInterface.TAG_MODEL)
        val camera = listOfNotNull(make, model?.removePrefix(make ?: "")?.trim()).joinToString(" ").ifBlank { null }
        val taken = tag(ExifInterface.TAG_DATETIME_ORIGINAL) ?: tag(ExifInterface.TAG_DATETIME)
        val takenAt = taken?.let { runCatching { SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(it)?.time }.getOrNull() }
        val shutter = exif?.getAttributeDouble(ExifInterface.TAG_EXPOSURE_TIME, 0.0)?.takeIf { it > 0 }?.let {
            if (it >= 1) "${"%.1f".format(it)}s" else "1/${(1 / it).toInt()}s"
        }
        val f = exif?.getAttributeDouble(ExifInterface.TAG_F_NUMBER, 0.0)?.takeIf { it > 0 }?.let { "f/${"%.1f".format(it)}" }
        val focal = exif?.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, 0.0)?.takeIf { it > 0 }?.let { "${"%.0f".format(it)} mm" }
        return PhotoMeta(
            name = name, importedAt = System.currentTimeMillis(), takenAt = takenAt,
            camera = camera, lens = tag(ExifInterface.TAG_LENS_MODEL),
            width = if (rotated) bounds.outHeight else bounds.outWidth,
            height = if (rotated) bounds.outWidth else bounds.outHeight,
            bytes = file.length(), iso = tag(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)?.let { "ISO $it" },
            shutter = shutter, aperture = f, focal = focal,
        )
    }

    /** Video facts via MediaMetadataRetriever; null if Android can't read it as a video. */
    private fun readVideoMeta(file: File, name: String): PhotoMeta? = runCatching {
        val r = android.media.MediaMetadataRetriever()
        try {
            r.setDataSource(file.path)
            fun key(k: Int) = r.extractMetadata(k)
            if (key(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) != "yes") return@runCatching null
            val w = key(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val h = key(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rot = key(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            val date = key(android.media.MediaMetadataRetriever.METADATA_KEY_DATE)?.let {
                runCatching { SimpleDateFormat("yyyyMMdd'T'HHmmss.SSS'Z'", Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }.parse(it)?.time }.getOrNull()
            }
            PhotoMeta(
                name = name, importedAt = System.currentTimeMillis(), takenAt = date,
                width = if (rot % 180 != 0) h else w, height = if (rot % 180 != 0) w else h,
                bytes = file.length(),
                durationMs = key(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0,
                hasAudio = key(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes",
            )
        } finally { r.release() }
    }.getOrNull()

    private fun writeMeta(id: String, meta: PhotoMeta) {
        val file = metaFile(id)
        synchronized(metaLock) {
            // Forgotten first, so a write that fails part-way can never leave an entry that differs from the file.
            metaCache.remove(id)
            writeStored(file, meta.toJson().toString())
            // Remembered only when the new file really took the old one's place (its temporary file is gone).
            if (file.exists() && !File(file.path + ".tmp").exists()) metaCache[id] = meta
        }
    }

    /** Photos whose facts can't be read are left alone; [UnreadableException] names them once the others are done. */
    suspend fun updateMeta(ids: Collection<String>, transform: (PhotoMeta) -> PhotoMeta) = withContext(Dispatchers.IO) {
        val unreadable = ids.filter { id -> photo(id).let { p -> if (!p.metaUnreadable) writeMeta(id, transform(p.meta)); p.metaUnreadable } }
        if (unreadable.isNotEmpty()) throw UnreadableException(unreadable.map(::metaFile))
    }

    /** Set aside earlier and readable again: what you chose then counts where nothing was chosen since. */
    private fun bringBackMeta(aside: File) {
        val id = aside.name.substringBefore(".meta.json")
        val old = runCatching { PhotoMeta.fromJson(JSONObject(aside.readText())) }.getOrNull() ?: return
        val now = photo(id)
        if (now.metaUnreadable || !now.original.exists()) return
        val m = now.meta
        val both = old.copy(rating = if (m.rating != 0) m.rating else old.rating, flag = if (m.flag != 0) m.flag else old.flag, albums = old.albums + m.albums)
        if (runCatching { writeMeta(id, both) }.isSuccess) aside.delete()
    }

    /**
     * "Start over" for files that can't be read: they are set aside, never deleted. A photo's own facts are read from the
     * photo again; its edit, versions, and the lists start empty.
     */
    suspend fun startOver(files: List<File>) = withContext(Dispatchers.IO) {
        for (f in files) {
            setAside(f)
            if (f.parentFile != dir || !f.name.endsWith(".meta.json")) continue
            val p = photo(f.name.removeSuffix(".meta.json"))
            if (p.original.exists()) writeMeta(p.id, (if (p.isVideo) readVideoMeta(p.original, p.meta.name) else readMeta(p.original, p.meta.name)) ?: p.meta)
        }
    }

    /** The photo's edits. Throws [UnreadableException] when there are edits that can't be read: that isn't "no edits". */
    suspend fun loadParams(photo: Photo): EditParams = withContext(Dispatchers.IO) { readParams(photo) }

    private fun readParams(photo: Photo) = readStored(photo.sidecar, EditParams(), EditParams::fromJson)

    /** Never over, or instead of, an edit that can't be read. */
    suspend fun saveParams(photo: Photo, params: EditParams) = withContext(Dispatchers.IO) {
        readParams(photo)
        if (params.isDefault()) photo.sidecar.delete() else writeStored(photo.sidecar, params.toJson())
        Unit
    }

    private fun versionList(photo: Photo) = StoredList(
        versionsFile(photo.id), { v: Version -> v.createdAt to v.name },
        parse = { text ->
            val a = JSONArray(text)
            (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Version(o.getString("name"), o.getLong("createdAt"), EditParams.fromJson(o.getJSONObject("params").toString()))
            }
        },
        write = { list ->
            val a = JSONArray()
            list.forEach { a.put(JSONObject().put("name", it.name).put("createdAt", it.createdAt).put("params", JSONObject(it.params.toJson()))) }
            a.toString()
        },
    )

    /**
     * The saved versions. An edit that was set aside and can be read again comes back as one of them. Throws
     * [UnreadableException] when they are there but can't be read.
     */
    suspend fun versions(photo: Photo): List<Version> = withContext(Dispatchers.IO) {
        val stored = versionList(photo)
        for (aside in asidesOf(photo.sidecar)) {
            val old = runCatching { EditParams.fromJson(aside.readText()) }.getOrNull() ?: continue
            val v = Version(tr(R.string.edit_from_before), aside.lastModified(), old)
            stored.change { list -> if (list.any { it.params == old }) list else list + v }
            aside.delete()
        }
        stored.read()
    }

    /** Changes what is saved, and returns the new list. */
    suspend fun changeVersions(photo: Photo, f: (List<Version>) -> List<Version>): List<Version> = withContext(Dispatchers.IO) { versionList(photo).change(f) }

    // ---- Albums ----

    private val albumList = StoredList(
        albumsFile, Album::id,
        parse = { text ->
            val a = JSONArray(text)
            (0 until a.length()).map { a.getJSONObject(it).let { o -> Album(o.getString("id"), o.getString("name")) } }
        },
        write = { list -> JSONArray().apply { list.forEach { put(JSONObject().put("id", it.id).put("name", it.name)) } }.toString() },
    )

    /** Throws [UnreadableException] when they are there but can't be read. */
    suspend fun albums(): List<Album> = withContext(Dispatchers.IO) { albumList.read() }

    suspend fun createAlbum(name: String): Album = withContext(Dispatchers.IO) {
        Album(UUID.randomUUID().toString(), name.trim().ifBlank { tr(R.string.album) }).also { a -> albumList.change { it + a } }
    }

    suspend fun renameAlbum(id: String, name: String) = withContext(Dispatchers.IO) {
        albumList.change { all -> all.map { if (it.id == id) it.copy(name = name.trim().ifBlank { it.name }) else it } }
    }

    suspend fun deleteAlbum(id: String) = withContext(Dispatchers.IO) {
        albumList.change { all -> all.filter { it.id != id } }
        photos().filter { id in it.meta.albums }.forEach { p -> writeMeta(p.id, p.meta.copy(albums = p.meta.albums - id)) }
    }

    suspend fun delete(photo: Photo) = withContext(Dispatchers.IO) {
        listOf(
            photo.original, photo.sidecar, photo.thumb, metaFile(photo.id), versionsFile(photo.id),
            com.vknxworks.lumenctrl.edit.Denoiser.fileFor(photo.original),
        ).forEach { it.delete() }
        dir.listFiles { f -> isAside(f.name) && f.name.startsWith("${photo.id}.") }?.forEach { it.delete() }
        aiFiles(photo.id).forEach { it.delete() }
        removalFiles(photo.id).forEach { it.delete() }
        musicFiles(photo.id).forEach { it.delete() }
        thumbDir.listFiles { f -> f.name.startsWith("${photo.id}_") }?.forEach { it.delete() }
        synchronized(metaLock) { metaCache.remove(photo.id) }
    }

    // ---- AI mask images (<id>.ai-<maskId>.png, source-aligned grayscale) ----

    private fun aiFiles(photoId: String) = dir.listFiles { f -> f.name.startsWith("$photoId.ai-") && f.name.endsWith(".png") }.orEmpty().toList()

    suspend fun saveAiMask(photo: Photo, maskId: String, bmp: Bitmap) = withContext(Dispatchers.IO) {
        val f = File(dir, "${photo.id}.ai-$maskId.png")
        val tmp = File(f.path + ".tmp")
        tmp.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        tmp.takePlaceOf(f)
    }

    suspend fun loadAiMasks(photo: Photo): Map<String, Bitmap> = withContext(Dispatchers.IO) {
        aiFiles(photo.id).mapNotNull { f ->
            val id = f.name.removePrefix("${photo.id}.ai-").removeSuffix(".png")
            BitmapFactory.decodeFile(f.path)?.let { id to it }
        }.toMap()
    }

    /**
     * Deletes AI masks, removals and music that neither the saved edit nor any saved version uses. What is used is read
     * from the files here, and when anything of that can't be read, or was set aside, nothing is deleted.
     */
    suspend fun prune(photo: Photo) = withContext(Dispatchers.IO) {
        if (dir.listFiles { f -> isAside(f.name) && f.name.startsWith("${photo.id}.") }?.isEmpty() != true) return@withContext
        val used = try { listOf(readParams(photo)) + versionList(photo).read().map { it.params } } catch (_: UnreadableException) { return@withContext }
        val masks = used.flatMap { p -> p.masks.map { it.id } }.toSet()
        val removals = used.flatMap { p -> p.removals.map { it.id } }.toSet()
        val music = used.mapNotNull { it.video.musicId }.toSet()
        aiFiles(photo.id).forEach { f -> if (f.name.removePrefix("${photo.id}.ai-").removeSuffix(".png") !in masks) f.delete() }
        removalFiles(photo.id).forEach { f -> if (f.name.removePrefix("${photo.id}.rm-").removeSuffix(".png") !in removals) f.delete() }
        musicFiles(photo.id).forEach { f -> if (f.name.removePrefix("${photo.id}.music-") !in music) f.delete() }
    }

    /** Forgets the remembered photo facts (after the library was deleted). */
    fun forgetCachedMeta() = synchronized(metaLock) { metaCache.clear() }

    // ---- Object removal patches (<id>.rm-<removalId>.png, see edit/Removals) ----

    private fun removalFiles(photoId: String) = dir.listFiles { f -> f.name.startsWith("$photoId.rm-") && f.name.endsWith(".png") }.orEmpty().toList()

    // ---- Video music (<id>.music-<musicId>, see model/VideoEdit) ----

    private fun musicFiles(photoId: String) = dir.listFiles { f -> f.name.startsWith("$photoId.music-") && !f.name.endsWith(".part") }.orEmpty().toList()

    suspend fun storageBytes(): Long = withContext(Dispatchers.IO) { dir.listFiles().orEmpty().sumOf { it.length() } }
}
