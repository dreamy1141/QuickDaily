package com.quickdaily

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingNoteExitPolicyTest {
    @Test
    fun closingSavesOnlyWhenEnabledAndNotEmpty() {
        assertTrue(FloatingNoteExitPolicy.shouldSave(true, true))
        assertFalse(FloatingNoteExitPolicy.shouldSave(false, true))
        assertFalse(FloatingNoteExitPolicy.shouldSave(true, false))
    }
}
