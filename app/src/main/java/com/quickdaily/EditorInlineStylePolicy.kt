package com.quickdaily

import androidx.compose.ui.text.TextRange

/** Inline Markdown styles and Obsidian-specific inserts used by both editors. */
object EditorInlineStylePolicy {
    private val linePrefix = Regex("""^\s*(?:>\s?)*(?:[-*+]\s(?:\[.\]\s)?|\d+\.\s|#{1,6}\s)?""")
    private val inlineStyles = listOf(
        Regex("""\*\*(\S|\S.*?\S)\*\*"""),
        Regex("""==(\S|\S.*?\S)=="""),
        Regex("""~~(\S|\S.*?\S)~~"""),
        Regex("""(?<![\\*])\*(?!\*)(\S|\S.*?\S)(?<!\*)\*(?!\*)"""),
        Regex("""`([^`\n]+)`"""),
    )

    /** Wraps or unwraps the selection. With no selection, opens, steps out of, or removes a pair. */
    fun toggle(text: String, selection: TextRange, delimiter: String): EditorTextActionResult {
        val start = selection.min.coerceIn(0, text.length)
        val end = selection.max.coerceIn(start, text.length)
        if (start == end) return toggleAtCursor(text, start, delimiter)

        val segments = styledSegments(text, start, end, delimiter[0])
        if (segments.isEmpty()) return EditorTextActionResult(text, selection)
        val remove = segments.all { isWrapped(text, it, delimiter) }
        val output = StringBuilder(text)
        var first = 0
        var last = 0
        segments.asReversed().forEachIndexed { index, segment ->
            val size = delimiter.length
            var from = segment.first
            var to = segment.last + 1
            if (remove) {
                output.delete(to, to + size).delete(from - size, from)
                from -= size
                to -= size
            } else if (!isWrapped(text, segment, delimiter)) {
                output.insert(to, delimiter).insert(from, delimiter)
                from += size
                to += size
            }
            if (index == 0) last = output.length - to
            first = from
        }
        return EditorTextActionResult(output.toString(), TextRange(first, output.length - last))
    }

    fun insertTag(text: String, selection: TextRange): EditorTextActionResult {
        val start = selection.min.coerceIn(0, text.length)
        val end = selection.max.coerceIn(start, text.length)
        val gap = if (start > 0 && !text[start - 1].isWhitespace()) " " else ""
        val tag = text.substring(start, end).trim().replace(Regex("\\s+"), "-")
        return EditorTextActionPolicy.insert(text, selection, "$gap#$tag")
    }

    fun callout(text: String, selection: TextRange): EditorTextActionResult {
        val (from, to) = lineBounds(text, selection)
        val block = text.substring(from, to).lines().joinToString("\n") { "> $it" }
        // A callout directly under a paragraph would be read as part of that paragraph.
        val gap = if (from > 0 && text.substring(0, from - 1).substringAfterLast('\n').isNotBlank()) "\n" else ""
        val insertion = "$gap> [!note]\n$block"
        return EditorTextActionResult(text.replaceRange(from, to, insertion), TextRange(from + insertion.length))
    }

    /** Uses the selection, or the current line when nothing is selected. */
    fun clearFormatting(text: String, selection: TextRange): EditorTextActionResult {
        val collapsed = selection.min == selection.max
        val (from, to) = if (collapsed) {
            lineBounds(text, selection)
        } else {
            selection.min.coerceIn(0, text.length) to selection.max.coerceIn(0, text.length)
        }
        val cleaned = text.substring(from, to).lines().joinToString("\n", transform = ::clearLine)
        val end = from + cleaned.length
        return EditorTextActionResult(
            text.replaceRange(from, to, cleaned),
            if (collapsed) TextRange(end) else TextRange(from, end),
        )
    }

    private fun clearLine(line: String): String {
        var result = line.replace(Regex("""^(\s*)#{1,6}\s+"""), "$1")
        inlineStyles.forEach { style -> result = style.replace(result) { it.groupValues[1] } }
        // Bold-italic leaves one more layer behind.
        inlineStyles.forEach { style -> result = style.replace(result) { it.groupValues[1] } }
        return result
    }

    private fun toggleAtCursor(text: String, cursor: Int, delimiter: String): EditorTextActionResult {
        val size = delimiter.length
        val before = opens(text, cursor, delimiter)
        val after = closes(text, cursor, delimiter)
        if (before && after) {
            return EditorTextActionResult(text.removeRange(cursor - size, cursor + size), TextRange(cursor - size))
        }
        if (after && isInsideStyle(text, cursor, delimiter)) {
            return EditorTextActionResult(text, TextRange(cursor + size))
        }
        val output = text.substring(0, cursor) + delimiter + delimiter + text.substring(cursor)
        return EditorTextActionResult(output, TextRange(cursor + size))
    }

    /** One range per non-blank line, without surrounding spaces, style marks or list markers. */
    private fun styledSegments(text: String, start: Int, end: Int, mark: Char): List<IntRange> = buildList {
        var lineStart = text.lastIndexOf('\n', start - 1) + 1
        while (lineStart < end) {
            val lineEnd = text.indexOf('\n', lineStart).let { if (it < 0) text.length else it }
            val prefix = linePrefix.find(text.substring(lineStart, lineEnd))?.value?.length ?: 0
            var from = maxOf(start, lineStart + prefix)
            var to = minOf(end, lineEnd)
            while (from < to && (text[from].isWhitespace() || text[from] == mark)) from++
            while (to > from && (text[to - 1].isWhitespace() || text[to - 1] == mark)) to--
            if (from < to) add(from until to)
            lineStart = lineEnd + 1
        }
    }

    private fun isWrapped(text: String, range: IntRange, delimiter: String): Boolean =
        opens(text, range.first, delimiter) && closes(text, range.last + 1, delimiter)

    private fun opens(text: String, position: Int, delimiter: String): Boolean =
        matches(text.substring(0, position).takeLastWhile { it == delimiter[0] }.length, delimiter)

    private fun closes(text: String, position: Int, delimiter: String): Boolean =
        matches(text.substring(position).takeWhile { it == delimiter[0] }.length, delimiter)

    /** Tells italic (1 or 3 stars) from bold (2 or 3 stars). */
    private fun matches(run: Int, delimiter: String): Boolean =
        if (delimiter == "*") run % 2 == 1 else run >= delimiter.length

    private fun isInsideStyle(text: String, cursor: Int, delimiter: String): Boolean {
        val lineStart = text.lastIndexOf('\n', cursor - 1) + 1
        val prefix = linePrefix.find(text.substring(lineStart, cursor))?.value?.length ?: 0
        val before = text.substring(lineStart + prefix, cursor)
        val runs = Regex(Regex.escape(delimiter[0].toString()) + "+").findAll(before)
        return runs.count { matches(it.value.length, delimiter) } % 2 == 1
    }

    private fun lineBounds(text: String, selection: TextRange): Pair<Int, Int> {
        val start = selection.min.coerceIn(0, text.length)
        val end = selection.max.coerceIn(start, text.length)
        val from = text.lastIndexOf('\n', start - 1) + 1
        val probe = if (end > start) end - 1 else end
        val to = text.indexOf('\n', probe).let { if (it < 0) text.length else it }
        return from to maxOf(from, to)
    }
}
