package com.vknxworks.lumenctrl.ui.editor

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorFrameTest {
    @Test fun aPhoneOnItsSideGetsThePanelBesideThePicture() {
        assertTrue(sideBySide(740f, 336f))
        assertFalse(sideBySide(360f, 716f))
        assertFalse(sideBySide(1280f, 760f)) // a tablet has the height for both
    }
}
