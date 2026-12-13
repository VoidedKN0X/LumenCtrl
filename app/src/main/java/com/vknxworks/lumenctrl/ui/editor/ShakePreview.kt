package com.vknxworks.lumenctrl.ui.editor

/**
 * The shake easter egg's surprise look, shown as a preview only: it is never part of the edit (nothing saved, no
 * history step) until the user taps Keep. [base] is the edit the look was made from and [look] that edit with the
 * random colours. The moment the edit changes in any other way (a slider, undo, another photo), the preview no
 * longer applies and the real edit shows again.
 */
internal data class ShakePreview<T>(val base: T, val look: T) {
    /** Whether the preview still belongs to [current]. */
    fun appliesTo(current: T): Boolean = current == base

    /** What the image shows: the look while it applies, otherwise the real edit. */
    fun shownFor(current: T): T = if (appliesTo(current)) look else current

    /** What Keep turns the edit into: the look, but only if the edit hasn't changed since the shake. */
    fun kept(current: T): T = if (appliesTo(current)) look else current
}
