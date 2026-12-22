package com.vknxworks.lumenctrl.ui

import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.vknxworks.lumenctrl.R
import com.vknxworks.lumenctrl.data.ProtectedFile
import com.vknxworks.lumenctrl.tr
import com.vknxworks.lumenctrl.ui.ctrl.CardShape
import com.vknxworks.lumenctrl.ui.ctrl.Ctrl
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButton
import com.vknxworks.lumenctrl.ui.ctrl.CtrlButtonStyle
import com.vknxworks.lumenctrl.ui.ctrl.CtrlType
import com.vknxworks.lumenctrl.ui.ctrl.PulseColors
import com.vknxworks.lumenctrl.ui.lock.GuardWindow

/**
 * A password dialog's own window: never in screenshots, screen recordings or casts (whatever "Hide in
 * screenshots" says), and no other app's floating window over it.
 */
@Composable
private fun SecretDialogWindow() {
    val view = LocalView.current
    DisposableEffect(view) {
        (view.parent as? DialogWindowProvider)?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { }
    }
    GuardWindow()
}

/** A password input in the series' squircle surface (dots instead of the text). */
@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, last: Boolean, onDone: () -> Unit = {}) {
    val c = Ctrl.colors
    Surface(shape = RoundedCornerShape(16.dp), color = PulseColors.Tile, modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) Text(label, style = CtrlType.body, color = c.muted)
            BasicTextField(
                value = value, onValueChange = { onChange(it.take(128)) }, singleLine = true,
                textStyle = CtrlType.body.copy(color = c.text),
                cursorBrush = SolidColor(c.accent),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = if (last) ImeAction.Done else ImeAction.Next),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            )
        }
    }
}

/**
 * Asks for a new password, typed twice, for a file that leaves the app. [plainLabel] adds a way out to an
 * unprotected file (the caller warns before writing one).
 */
@Composable
fun NewPasswordDialog(
    title: String,
    body: String,
    confirm: String,
    onDismiss: () -> Unit,
    plainLabel: String? = null,
    onPlain: () -> Unit = {},
    onPassword: (CharArray) -> Unit,
) {
    val c = Ctrl.colors
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    val problem = ProtectedFile.passwordProblem(first, second)
    fun submit() {
        tried = true
        if (problem == null) onPassword(first.toCharArray())
    }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = c.surface, shape = CardShape,
        title = { Text(title, style = CtrlType.title, color = c.text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SecretDialogWindow()
                Text(body, color = c.muted)
                PasswordField(first, { first = it }, tr(R.string.protect_password), last = false)
                PasswordField(second, { second = it }, tr(R.string.protect_password_repeat), last = true, onDone = ::submit)
                if (tried && problem != null) {
                    Text(
                        tr(if (problem == ProtectedFile.PasswordProblem.TOO_SHORT) R.string.protect_password_short else R.string.protect_password_mismatch),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error, style = CtrlType.body,
                    )
                }
                if (plainLabel != null) CtrlButton(plainLabel, onClick = onPlain, style = CtrlButtonStyle.Ghost)
            }
        },
        confirmButton = { CtrlButton(confirm, onClick = ::submit, style = CtrlButtonStyle.Accent) },
        dismissButton = { CtrlButton(tr(R.string.cancel), onClick = onDismiss, style = CtrlButtonStyle.Ghost) },
    )
}

/** Asks for the password of a protected file. [error] shows under the field (wrong password); [busy] while it is tried. */
@Composable
fun EnterPasswordDialog(
    title: String,
    body: String,
    confirm: String,
    error: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onPassword: (CharArray) -> Unit,
) {
    val c = Ctrl.colors
    var text by remember { mutableStateOf("") }
    fun submit() {
        if (!busy && text.isNotEmpty()) onPassword(text.toCharArray())
    }
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() }, containerColor = c.surface, shape = CardShape,
        title = { Text(title, style = CtrlType.title, color = c.text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SecretDialogWindow()
                Text(body, color = c.muted)
                PasswordField(text, { text = it }, tr(R.string.protect_password), last = true, onDone = ::submit)
                if (busy) Text(tr(R.string.protect_working), color = c.muted, style = CtrlType.body)
                else if (error != null) Text(error, color = androidx.compose.material3.MaterialTheme.colorScheme.error, style = CtrlType.body)
            }
        },
        confirmButton = { CtrlButton(confirm, onClick = ::submit, style = CtrlButtonStyle.Accent) },
        dismissButton = { CtrlButton(tr(R.string.cancel), onClick = { if (!busy) onDismiss() }, style = CtrlButtonStyle.Ghost) },
    )
}
