package com.vknxworks.lumenctrl.render

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * The frame rate and bit rate an export is encoded with. Every frame of the clip is rendered and keeps its own
 * time, so the result has the source's frame rate; the encoder is told that rate (it plans its bits by it) and
 * gets enough bits for it, instead of always being set up for 30 frames a second.
 */
object VideoRate {
    const val DEFAULT_FPS = 30
    const val MAX_FPS = 240
    private const val MIN_BITS = 4_000_000L
    private const val MAX_BITS = 120_000_000L

    /**
     * Frames per second of a clip played at [speed]: what the file says ([reported], when it says something
     * believable), else worked out from [frames] over [durationUs], else [DEFAULT_FPS].
     */
    fun of(reported: Float?, frames: Long?, durationUs: Long?, speed: Float = 1f): Int {
        val source = reported?.takeIf { it.isFinite() && it >= 1f && it <= MAX_FPS }
            ?: if (frames != null && durationUs != null && frames > 1 && durationUs > 0) (frames * 1_000_000.0 / durationUs).toFloat().takeIf { it >= 1f && it <= MAX_FPS } else null
        val played = (source ?: DEFAULT_FPS.toFloat()) * (if (speed.isFinite() && speed > 0f) speed else 1f)
        return played.roundToInt().coerceIn(1, MAX_FPS)
    }

    /** One rate for a reel of several clips: the highest, so no clip is short of bits. */
    fun ofReel(rates: List<Int>): Int = rates.maxOrNull()?.coerceIn(1, MAX_FPS) ?: DEFAULT_FPS

    /** Bits per second for [width] x [height] at [fps]: as before at 30, in proportion above and below it. */
    fun bitRate(width: Int, height: Int, fps: Int): Int =
        max(MIN_BITS, (width.toLong() * height * fps.coerceIn(1, MAX_FPS) * 0.13).toLong()).coerceAtMost(MAX_BITS).toInt()
}
