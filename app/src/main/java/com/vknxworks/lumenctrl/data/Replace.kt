package com.vknxworks.lumenctrl.data

import java.io.File
import java.io.IOException

/**
 * This finished file takes [target]'s place in one step. When that fails, [target] stays as it was and this throws:
 * nothing is ever deleted to make room, as that could cost the only good copy.
 */
internal fun File.takePlaceOf(target: File) {
    if (!renameTo(target)) throw IOException("can't replace ${target.name}")
}
