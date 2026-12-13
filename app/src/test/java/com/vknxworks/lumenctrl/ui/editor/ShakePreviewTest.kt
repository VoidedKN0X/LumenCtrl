package com.vknxworks.lumenctrl.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakePreviewTest {
    private val preview = ShakePreview(base = "edit", look = "edit+disco")

    @Test
    fun showsTheLookOnlyOverTheEditItWasMadeFrom() {
        assertTrue(preview.appliesTo("edit"))
        assertEquals("edit+disco", preview.shownFor("edit"))
        assertFalse(preview.appliesTo("edit+slider"))
        assertEquals("edit+slider", preview.shownFor("edit+slider"))
    }

    @Test
    fun keepNeverOverwritesALaterChange() {
        assertEquals("edit+disco", preview.kept("edit"))
        assertEquals("edit+slider", preview.kept("edit+slider"))
    }
}
