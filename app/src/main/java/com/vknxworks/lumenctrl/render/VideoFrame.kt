package com.vknxworks.lumenctrl.render

import kotlin.math.max
import kotlin.math.roundToInt

/** The size of an exported video, and where a clip's picture goes in it. */
object VideoFrame {
    /** Every H.264 encoder takes sizes in these steps. */
    const val STEP = 16

    /**
     * The size for a picture of [aspect] (width / height) whose long edge is [long]: the exact one, in even numbers,
     * when the encoder [takes] it, otherwise rounded down to steps of 16.
     */
    fun size(aspect: Float, long: Int, takes: (Int, Int) -> Boolean): Pair<Int, Int> {
        val w = if (aspect >= 1f) long.toFloat() else long * aspect
        val h = if (aspect >= 1f) long / aspect else long.toFloat()
        val even = (w / 2).roundToInt().coerceAtLeast(1) * 2 to (h / 2).roundToInt().coerceAtLeast(1) * 2
        if (takes(even.first, even.second)) return even
        return (w.roundToInt() / STEP).coerceAtLeast(1) * STEP to (h.roundToInt() / STEP).coerceAtLeast(1) * STEP
    }

    /**
     * Where a picture of [aspect] goes in a frame of [ow] x [oh]. A frame that is only smaller because of its steps is
     * filled, and the few lines too many fall off its edges: fitted in, a film of 1920 x 1080 would get a black line on
     * both sides of 1920 x 1072. Another shape, in a reel, stands whole between black bars.
     */
    fun place(ow: Int, oh: Int, aspect: Float): EditorRenderer.Companion.Rect4 {
        val scale = max(ow / aspect, oh.toFloat())
        val w = (scale * aspect).roundToInt()
        val h = scale.roundToInt()
        if (w < ow + STEP && h < oh + STEP) return EditorRenderer.Companion.Rect4(Math.floorDiv(ow - w, 2), Math.floorDiv(oh - h, 2), w, h)
        return EditorRenderer.fitRect(ow, oh, aspect)
    }
}
