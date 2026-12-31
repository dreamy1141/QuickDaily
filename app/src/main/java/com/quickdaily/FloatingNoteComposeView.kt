package com.quickdaily

import android.content.Context
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy

/** Delivers hardware Back to the Service window even while an IME owns the input connection. */
internal class FloatingNoteComposeView(
    context: Context,
    private val onBackRequested: () -> Unit,
    private val onTouchInside: () -> Unit = {},
    private val onTouchOutside: () -> Unit = {},
) : FrameLayout(context) {
    private val composeView = ComposeView(context).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
    }
    private var backDown = false

    init {
        addView(
            composeView,
            LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    fun setComposeContent(content: @Composable () -> Unit) {
        composeView.setContent(content)
    }

    fun disposeComposition() {
        composeView.disposeComposition()
    }

    override fun dispatchKeyEventPreIme(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            return consumeBack(event)
        }
        return super.dispatchKeyEventPreIme(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            return consumeBack(event)
        }
        return super.dispatchKeyEvent(event)
    }

    /** A touch elsewhere belongs to the app behind: release focus, never close the note. */
    override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
        when (event.actionMasked) {
            android.view.MotionEvent.ACTION_OUTSIDE -> {
                onTouchOutside()
                return true
            }
            android.view.MotionEvent.ACTION_DOWN -> onTouchInside()
        }
        return super.dispatchTouchEvent(event)
    }

    private var showKeyboardOnFocus = false

    /** Asks for the keyboard as soon as this window has input focus again. */
    fun requestKeyboardOnFocus() {
        showKeyboardOnFocus = true
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (!hasWindowFocus || !showKeyboardOnFocus) return
        showKeyboardOnFocus = false
        post { findFocus()?.let { FloatingNoteImeController.show(it) { _, _ -> } } }
    }

    private fun consumeBack(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            backDown = true
        } else if (event.action == KeyEvent.ACTION_UP && backDown) {
            backDown = false
            onBackRequested()
        }
        return true
    }
}
