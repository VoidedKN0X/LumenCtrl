package com.vknxworks.lumenctrl.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/** Fewer rounds than the real 600,000 keep the tests quick; the format is the same. */
class ProtectedFileTest {
    private val rounds = 1_000
    private val pw get() = "correct horse".toCharArray()

    private fun problem(block: () -> Unit): ProtectedProblem = try {
        block(); fail("expected a ProtectedFileException"); throw AssertionError()
    } catch (e: ProtectedFileException) {
        e.problem
    }

    @Test fun roundTrip() {
        val plain = "date,time,type\r\n2026-01-01,10:00:00,incoming\r\n".toByteArray()
        val sealed = ProtectedFile.seal(plain, pw, rounds)
        assertTrue(ProtectedFile.isProtected(sealed))
        assertFalse(String(sealed, Charsets.ISO_8859_1).contains("incoming"))
        assertArrayEquals(plain, ProtectedFile.open(sealed, pw))
    }

    @Test fun emptyAndSeveralChunks() {
        assertArrayEquals(ByteArray(0), ProtectedFile.open(ProtectedFile.seal(ByteArray(0), pw, rounds), pw))
        val big = ByteArray(2 * ProtectedFile.CHUNK + 12345) { (it * 31).toByte() }
        val out = ByteArrayOutputStream()
        ProtectingOutputStream(out, pw, rounds).use { s -> big.asList().chunked(70_001).forEach { s.write(it.toByteArray()) } }
        val back = OpeningInputStream(ByteArrayInputStream(out.toByteArray()), pw).use { it.readBytes() }
        assertArrayEquals(big, back)
        // Exactly one chunk: the full chunk is also the last one.
        val one = ByteArray(ProtectedFile.CHUNK) { 7 }
        assertArrayEquals(one, ProtectedFile.open(ProtectedFile.seal(one, pw, rounds), pw))
    }

    @Test fun wrongPasswordIsRefused() {
        val sealed = ProtectedFile.seal("secret".toByteArray(), pw, rounds)
        assertEquals(ProtectedProblem.WRONG_PASSWORD, problem { ProtectedFile.open(sealed, "wrong horse!".toCharArray()) })
    }

    @Test fun ordinaryFileIsNotProtected() {
        assertFalse(ProtectedFile.isProtected("BEGIN:VCARD".toByteArray()))
        assertEquals(ProtectedProblem.NOT_PROTECTED, problem { ProtectedFile.open("date,time\r\n".toByteArray(), pw) })
        assertEquals(ProtectedProblem.NOT_PROTECTED, problem { ProtectedFile.open(ByteArray(3), pw) })
    }

    @Test fun changedOrCutOffFilesAreRefused() {
        val big = ByteArray(ProtectedFile.CHUNK + 500) { it.toByte() }
        val sealed = ProtectedFile.seal(big, pw, rounds)
        // Cut off in the middle, and right after the first (not last) chunk.
        assertEquals(ProtectedProblem.CUT_OFF, problem { ProtectedFile.open(sealed.copyOf(sealed.size - 10), pw) })
        val headerLen = ProtectedFile.MAGIC.size + 16 + 4 + 4
        val firstChunkEnd = headerLen + 4 + ProtectedFile.CHUNK + 16
        assertEquals(ProtectedProblem.CUT_OFF, problem { ProtectedFile.open(sealed.copyOf(firstChunkEnd), pw) })
        // One changed byte in the second chunk.
        val changed = sealed.clone().also { it[it.size - 20] = (it[it.size - 20] + 1).toByte() }
        assertEquals(ProtectedProblem.DAMAGED, problem { ProtectedFile.open(changed, pw) })
        // Header cut off.
        assertEquals(ProtectedProblem.CUT_OFF, problem { ProtectedFile.open(sealed.copyOf(headerLen - 2), pw) })
    }

    @Test fun twoFilesNeverShareSaltOrNonce() {
        val a = ProtectedFile.seal("same".toByteArray(), pw, rounds)
        val b = ProtectedFile.seal("same".toByteArray(), pw, rounds)
        assertFalse(a.contentEquals(b))
    }

    @Test fun passwordRules() {
        assertEquals(ProtectedFile.PasswordProblem.TOO_SHORT, ProtectedFile.passwordProblem("short", "short"))
        assertEquals(ProtectedFile.PasswordProblem.MISMATCH, ProtectedFile.passwordProblem("long enough", "long enougj"))
        assertNull(ProtectedFile.passwordProblem("long enough", "long enough"))
    }

    @Test fun realRoundCountIsInTheHeader() {
        val sealed = ProtectedFile.seal("x".toByteArray(), pw)
        val rounds = java.nio.ByteBuffer.wrap(sealed, ProtectedFile.MAGIC.size + 16, 4).int
        assertEquals(600_000, rounds)
        assertArrayEquals("x".toByteArray(), ProtectedFile.open(sealed, pw))
    }
}
