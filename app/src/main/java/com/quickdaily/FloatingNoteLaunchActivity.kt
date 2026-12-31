package com.quickdaily

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings

/** Invisible step between a home-screen widget and the pop-up note. */
class FloatingNoteLaunchActivity : LocalizedComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BetaLogger.init(this)
        val request = FloatingNoteRequest(
            source = FloatingNoteSource.WIDGET,
            returnToHomeAfterClose = false,
            targetRelativePath = intent.getStringExtra(EXTRA_TARGET)?.takeIf(String::isNotBlank),
            displayTitle = intent.getStringExtra(EXTRA_TITLE),
            rememberTarget = intent.getBooleanExtra(EXTRA_REMEMBER_TARGET, true),
        )
        val shown = Settings.canDrawOverlays(this) &&
            FloatingNoteControllerProvider.forContext(this).showOrFocus(request)
        if (!shown) FloatingNoteEntryPolicy.requestOverlayPermission(this)
        finish()
        overridePendingTransition(0, 0)
    }

    companion object {
        private const val EXTRA_TARGET = "target"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_REMEMBER_TARGET = "remember_target"

        fun intent(
            context: Context,
            target: String? = null,
            title: String? = null,
            rememberTarget: Boolean = true,
        ): Intent = Intent(context, FloatingNoteLaunchActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(EXTRA_TARGET, target)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_REMEMBER_TARGET, rememberTarget)
        }
    }
}
