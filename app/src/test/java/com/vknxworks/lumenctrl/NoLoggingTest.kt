package com.vknxworks.lumenctrl

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * LumenCtrl writes nothing to the system log: no `Log.*`, `println` or stack traces in the app's code, so
 * addresses, names, numbers and tokens can't leak there. This test fails when such a call is added.
 */
class NoLoggingTest {
    private val forbidden = Regex("""\bLog\.(v|d|i|w|e|wtf)\(|\bprintln\(|\bprint\(|\.printStackTrace\(|\bTimber\.|System\.(out|err)\b""")

    @Test fun noLoggingCallsInTheApp() {
        val src = sequenceOf("src/main/java", "app/src/main/java").map(::File).firstOrNull { it.isDirectory }
        assertTrue("source folder not found from " + File(".").absolutePath, src != null)
        val hits = src!!.walkTopDown().filter { it.isFile && it.extension == "kt" }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, line ->
                val code = line.substringBefore("//")
                if (forbidden.containsMatchIn(code)) f.path + ":" + (i + 1) + ": " + line.trim() else null
            }
        }.toList()
        assertTrue("logging calls found:\n" + hits.joinToString("\n"), hits.isEmpty())
    }
}
