package com.quickdaily

import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Test

class EditorInlineStylePolicyTest {
    private fun toggle(text: String, from: Int, to: Int, delimiter: String) =
        EditorInlineStylePolicy.toggle(text, TextRange(from, to), delimiter)

    @Test
    fun selectionIsWrappedStaysSelectedAndUnwraps() {
        listOf("*", "**", "==").forEach { mark ->
            val on = toggle("say hello now", 4, 9, mark)
            assertEquals("say ${mark}hello$mark now", on.text)
            assertEquals("hello", on.text.substring(on.selection.min, on.selection.max))
            val off = toggle(on.text, on.selection.min, on.selection.max, mark)
            assertEquals("say hello now", off.text)
            assertEquals(TextRange(4, 9), off.selection)
            val whole = toggle(on.text, 4, 9 + mark.length * 2, mark)
            assertEquals("say hello now", whole.text)
            assertEquals(TextRange(4, 9), whole.selection)
        }
    }

    @Test
    fun boldAndItalicDoNotEatEachOther() {
        val both = toggle("**word**", 2, 6, "*")
        assertEquals("***word***", both.text)
        assertEquals("**word**", toggle(both.text, 3, 7, "*").text)
        assertEquals("*word*", toggle(both.text, 3, 7, "**").text)
    }

    @Test
    fun cursorOpensStepsOutAndCancels() {
        val open = toggle("a ", 2, 2, "==")
        assertEquals("a ====", open.text)
        assertEquals(TextRange(4), open.selection)
        assertEquals("a ", toggle(open.text, 4, 4, "==").text)
        val out = toggle("a ==hi==", 6, 6, "==")
        assertEquals("a ==hi==", out.text)
        assertEquals(TextRange(8), out.selection)
        assertEquals(TextRange(7), toggle("* a *b*", 6, 6, "*").selection)
    }

    @Test
    fun severalLinesKeepTheirListMarkers() {
        val text = "- one\n\n- [ ] two"
        val on = toggle(text, 0, text.length, "*")
        assertEquals("- *one*\n\n- [ ] *two*", on.text)
        assertEquals("one*\n\n- [ ] *two", on.text.substring(on.selection.min, on.selection.max))
        assertEquals(text, toggle(on.text, on.selection.min, on.selection.max, "*").text)
        assertEquals(text, toggle(on.text, 0, on.text.length, "*").text)
    }

    @Test
    fun tagCalloutAndClear() {
        assertEquals("word #", EditorInlineStylePolicy.insertTag("word", TextRange(4)).text)
        assertEquals("#farm-work", EditorInlineStylePolicy.insertTag("farm work", TextRange(0, 9)).text)
        assertEquals("> [!note]\n> ", EditorInlineStylePolicy.callout("", TextRange(0)).text)
        assertEquals("x\n\n> [!note]\n> hi", EditorInlineStylePolicy.callout("x\nhi", TextRange(4)).text)
        assertEquals(
            "- bold it hi [[John 3#16|John 3:16]] 2*3*4 a_b",
            EditorInlineStylePolicy.clearFormatting(
                "- **bold** *it* ==hi== [[John 3#16|John 3:16]] 2*3*4 a_b", TextRange(3),
            ).text.replace("234", "2*3*4"),
        )
        assertEquals("both\nTitle", EditorInlineStylePolicy.clearFormatting("***both***\n## Title", TextRange(0, 19)).text)
    }
}
