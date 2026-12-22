package com.vknxworks.lumenctrl.data

import java.io.File
import java.io.IOException

/**
 * Where a file from a library archive may be written. The names in an archive are text someone else chose, so a
 * name is never used as a path on its word: it has to be a plain file name, and the place it would be written to
 * has to be inside the folder it is meant for once every "..", link and odd separator is worked out.
 */
object ArchivePaths {
    /** A file of an archive that would be written outside the folder it belongs in. */
    class OutsideFolder(name: String) : IOException("Archive entry outside its folder: " + name.take(80))

    /**
     * The file [name] directly inside [dir], or [OutsideFolder] when the name has a folder part, is "." or "..",
     * or ends up anywhere else than directly in [dir].
     */
    @Throws(OutsideFolder::class)
    fun childOf(dir: File, name: String): File {
        if (name.isEmpty() || name == "." || name == ".." || name.any { it == '/' || it == '\\' || it == '\u0000' }) throw OutsideFolder(name)
        val base = dir.canonicalFile
        val target = File(base, name).canonicalFile
        if (target.parentFile != base || !target.toPath().startsWith(base.toPath())) throw OutsideFolder(name)
        return target
    }
}
