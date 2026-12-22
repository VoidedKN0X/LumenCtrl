package com.vknxworks.lumenctrl.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vknxworks.lumenctrl.ui.ctrl.pulseBackground

/**
 * Where an editor's parts go. Upright: the picture, then [below] (a timeline or a notice), the tool's [panel] and the
 * tool [bar] under each other. On its side, where there is no height for all of that, the picture keeps the left and
 * the panel and bar stand to the right of it. The parts are only placed differently, never made again, so turning the
 * phone keeps the zoom, the player and the panel as they were.
 */
@Composable
internal fun EditorFrame(
    panelHeight: Dp,
    top: @Composable () -> Unit,
    picture: @Composable () -> Unit,
    below: @Composable () -> Unit,
    panel: @Composable () -> Unit,
    bar: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box(propagateMinConstraints = true) { top() }
            Box(propagateMinConstraints = true) { picture() }
            Box { below() }
            Box(propagateMinConstraints = true) { panel() }
            Box { bar() }
        },
        modifier = Modifier.fillMaxSize().pulseBackground().systemBarsPadding().displayCutoutPadding(),
    ) { parts, constraints ->
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val gap = 8.dp.roundToPx()
        val beside = sideBySide(w.toDp().value, h.toDp().value)
        val panelW = if (beside) (w * 0.45f).toInt().coerceIn(minOf(340.dp.roundToPx(), w / 2), maxOf(420.dp.roundToPx(), w / 3)) else w
        val leftW = if (beside) w - panelW else w
        fun row(width: Int) = Constraints(minWidth = width, maxWidth = width, maxHeight = h)
        val topP = parts[0].measure(row(w))
        val belowP = parts[2].measure(Constraints(maxWidth = leftW, maxHeight = h))
        val barP = parts[4].measure(Constraints(maxWidth = panelW, maxHeight = h))
        val room = (h - topP.height).coerceAtLeast(0)
        val panelH = if (beside) (room - barP.height).coerceAtLeast(0) else panelHeight.roundToPx().coerceAtMost((room - barP.height).coerceAtLeast(0))
        val panelP = parts[3].measure(Constraints.fixed(panelW, panelH))
        val pictureH = (room - gap - belowP.height - if (beside) 0 else panelH + barP.height).coerceAtLeast(0)
        val pictureP = parts[1].measure(Constraints.fixed(leftW, pictureH))
        layout(w, h) {
            topP.place(0, 0)
            pictureP.place(0, topP.height + gap)
            belowP.place(0, topP.height + gap + pictureH)
            val panelX = if (beside) leftW else 0
            val panelY = if (beside) topP.height else topP.height + gap + pictureH + belowP.height
            panelP.place(panelX, panelY)
            barP.place(panelX, panelY + panelH)
        }
    }
}

/** Side by side when the window is wider than it is high and too low for the picture above a panel (dp). */
internal fun sideBySide(width: Float, height: Float): Boolean = width > height && height < 600f
