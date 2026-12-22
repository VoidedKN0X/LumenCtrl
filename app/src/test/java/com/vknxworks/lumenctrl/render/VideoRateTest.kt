package com.vknxworks.lumenctrl.render

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoRateTest {
    @Test fun theSourcesRateIsKept() {
        assertEquals(60, VideoRate.of(60f, null, null))
        assertEquals(24, VideoRate.of(23.976f, null, null))
        assertEquals(30, VideoRate.of(29.97f, null, null))
        assertEquals(120, VideoRate.of(120f, null, null))
    }

    @Test fun aFileThatDoesNotSayIsCounted() {
        // 600 frames in 10 seconds.
        assertEquals(60, VideoRate.of(null, 600, 10_000_000))
        // A rate that can't be right is ignored in favour of the count.
        assertEquals(25, VideoRate.of(0f, 250, 10_000_000))
        assertEquals(25, VideoRate.of(Float.NaN, 250, 10_000_000))
        assertEquals(50, VideoRate.of(9000f, 500, 10_000_000))
        // Nothing to go on: 30, as before.
        assertEquals(30, VideoRate.of(null, null, null))
        assertEquals(30, VideoRate.of(null, 1, 0))
    }

    @Test fun speedChangesHowManyFramesASecondArePlayed() {
        assertEquals(60, VideoRate.of(30f, null, null, speed = 2f))
        assertEquals(15, VideoRate.of(30f, null, null, speed = 0.5f))
        assertEquals(240, VideoRate.of(120f, null, null, speed = 4f))
        assertEquals(30, VideoRate.of(30f, null, null, speed = 0f))
    }

    @Test fun aReelUsesItsFastestClip() {
        assertEquals(60, VideoRate.ofReel(listOf(30, 60, 24)))
        assertEquals(30, VideoRate.ofReel(emptyList()))
    }

    @Test fun bitsFollowTheFrameRate() {
        val at30 = VideoRate.bitRate(1920, 1080, 30)
        assertEquals((1920L * 1080 * 30 * 0.13).toInt(), at30) // what every export got before
        assertEquals(at30 * 2, VideoRate.bitRate(1920, 1080, 60))
        assertEquals(4_000_000, VideoRate.bitRate(320, 240, 30))
        assertTrue(VideoRate.bitRate(3840, 2160, 240) <= 120_000_000)
    }
}
