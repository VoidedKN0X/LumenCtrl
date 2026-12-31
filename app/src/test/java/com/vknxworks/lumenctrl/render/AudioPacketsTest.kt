package com.vknxworks.lumenctrl.render

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPacketsTest {
    @Test
    fun `the first packet stands at the start and each one 21 and a third ms after the last`() {
        assertEquals(0L, AudioMix.packetUs(0))
        assertEquals(21_333L, AudioMix.packetUs(1))
        assertEquals(64_000L, AudioMix.packetUs(3))
        assertEquals(3_600_000_000L, AudioMix.packetUs(168_750))
    }

    @Test
    fun `the last frame gets a packet too`() {
        assertEquals(0L, AudioMix.packetsFor(0))
        assertEquals(1L, AudioMix.packetsFor(1))
        assertEquals(1L, AudioMix.packetsFor(1024))
        assertEquals(2L, AudioMix.packetsFor(1025))
        assertEquals(188L, AudioMix.packetsFor(4L * 48_000))
    }
}
