package com.vknxworks.lumenctrl.render

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoFrameTest {
    private val all = { _: Int, _: Int -> true }
    private val sixteens = { w: Int, h: Int -> w % 16 == 0 && h % 16 == 0 }

    @Test fun `a film keeps its own size when the encoder takes it`() {
        assertEquals(1920 to 1080, VideoFrame.size(1920f / 1080, 1920, all))
        assertEquals(1080 to 1920, VideoFrame.size(1080f / 1920, 1920, all))
        assertEquals(1280 to 720, VideoFrame.size(16f / 9, 1280, all))
    }

    @Test fun `every size is even`() {
        for (a in 30..300) for (long in intArrayOf(720, 853, 1280, 1920, 3840)) {
            val (w, h) = VideoFrame.size(a / 100f, long, all)
            assertTrue("$a $long: $w x $h", w % 2 == 0 && h % 2 == 0 && w > 0 && h > 0 && maxOf(w, h) <= long + 1)
        }
    }

    @Test fun `steps of 16 when the encoder wants them`() {
        assertEquals(1920 to 1072, VideoFrame.size(1920f / 1080, 1920, sixteens))
        assertEquals(1072 to 1920, VideoFrame.size(1080f / 1920, 1920, sixteens))
        assertEquals(16 to 16, VideoFrame.size(1f, 9) { _, _ -> false })
    }

    @Test fun `a frame that is a little smaller is filled, without a line at its edges`() {
        for (a in 30..300) for (long in intArrayOf(720, 853, 1280, 1920, 3840)) for (takes in listOf(all, sixteens)) {
            val aspect = a / 100f
            val (w, h) = VideoFrame.size(aspect, long, takes)
            val r = VideoFrame.place(w, h, aspect)
            assertTrue("$a $long: $w x $h, $r", r.x <= 0 && r.y <= 0 && r.x + r.w >= w && r.y + r.h >= h)
        }
    }

    @Test fun `another shape stands whole between bars`() {
        val r = VideoFrame.place(1920, 1080, 1080f / 1920)
        assertEquals(1080, r.h)
        assertTrue(r.w in 600..615 && r.x > 600)
        val s = VideoFrame.place(1920, 1080, 4f / 3)
        assertEquals(EditorRenderer.Companion.Rect4(240, 0, 1440, 1080), s)
    }
}
