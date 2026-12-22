package com.vknxworks.lumenctrl.ui.ctrl

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest

/**
 * Asks the keyboard not to learn from anything typed in [content] (`IME_FLAG_NO_PERSONALIZED_LEARNING`): names,
 * numbers, addresses and searches typed in LumenCtrl don't end up in the keyboard's suggestions or its
 * vendor's sync. Word suggestions the keyboard already knows keep working. It is a request: a keyboard can
 * ignore it. Wrapped around the whole app by the theme, so every text field and dialog gets it.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PrivateKeyboard(content: @Composable () -> Unit) {
    val interceptor = remember {
        PlatformTextInputInterceptor { request, next ->
            next.startInputMethod(NoLearningRequest(request))
        }
    }
    InterceptPlatformTextInput(interceptor, content)
}

private class NoLearningRequest(private val inner: PlatformTextInputMethodRequest) : PlatformTextInputMethodRequest {
    override fun createInputConnection(outAttributes: EditorInfo): InputConnection =
        inner.createInputConnection(outAttributes).also {
            outAttributes.imeOptions = outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        }
}
