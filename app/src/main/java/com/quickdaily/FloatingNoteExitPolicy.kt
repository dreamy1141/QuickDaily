package com.quickdaily

internal object FloatingNoteExitPolicy {
    /** Closing never discards text: it is either saved to the note or kept as a draft. */
    fun shouldSave(saveOnClose: Boolean, hasContent: Boolean): Boolean = saveOnClose && hasContent
}
