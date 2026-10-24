package com.navratan.prepareit.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navratan.prepareit.ui.theme.PrepTheme
import com.navratan.prepareit.ui.theme.PrepareItTheme
import com.navratan.prepareit.ui.theme.Spacing

/**
 * Lightweight, dependency-free Markdown renderer for on-device model output.
 * Supports headings, bold/italic, inline code, fenced code blocks, bullet and
 * numbered lists, blockquotes and links — the common subset LLMs emit.
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
) {
    val colors = PrepTheme.colors
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> Text(
                    text = annotateInline(block.text, colors.surfaceAlt, colors.coral),
                    style = headingStyle(block.level),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                is MdBlock.Paragraph -> Text(
                    text = annotateInline(block.text, colors.surfaceAlt, colors.coral),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                is MdBlock.Bullets -> Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    block.items.forEach { item ->
                        MarkdownListRow(marker = "•", content = item, colors.surfaceAlt, colors.coral)
                    }
                }

                is MdBlock.Ordered -> Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    block.items.forEachIndexed { idx, item ->
                        MarkdownListRow(marker = "${idx + 1}.", content = item, colors.surfaceAlt, colors.coral)
                    }
                }

                is MdBlock.Quote -> Row(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = colors.coral,
                        modifier = Modifier
                            .width(3.dp)
                            .padding(end = Spacing.sm),
                    ) {}
                    Text(
                        text = annotateInline(block.text, colors.surfaceAlt, colors.coral),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                    )
                }

                is MdBlock.Code -> Surface(
                    color = colors.surfaceAlt,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = block.text,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(Spacing.md),
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownListRow(marker: String, content: String, codeBg: Color, accent: Color) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$marker ",
            style = MaterialTheme.typography.bodyLarge,
            color = PrepTheme.colors.muted,
        )
        Text(
            text = annotateInline(content, codeBg, accent),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun headingStyle(level: Int) = when (level) {
    1 -> MaterialTheme.typography.headlineSmall
    2 -> MaterialTheme.typography.titleLarge
    3 -> MaterialTheme.typography.titleMedium
    else -> MaterialTheme.typography.titleSmall
}

// --- Parsing ---------------------------------------------------------------

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Bullets(val items: List<String>) : MdBlock
    data class Ordered(val items: List<String>) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class Code(val text: String) : MdBlock
}

private val bulletRegex = Regex("^[-*+]\\s+")
private val orderedRegex = Regex("^\\d+\\.\\s+")
private val headingRegex = Regex("^#{1,6}\\s+")

private fun parseMarkdownBlocks(md: String): List<MdBlock> {
    val lines = md.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<MdBlock>()
    val para = StringBuilder()

    fun flushPara() {
        if (para.isNotBlank()) blocks.add(MdBlock.Paragraph(para.toString().trim()))
        para.setLength(0)
    }

    var i = 0
    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()
        when {
            trimmed.startsWith("```") -> {
                flushPara()
                val sb = StringBuilder()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    sb.append(lines[i]).append('\n')
                    i++
                }
                if (i < lines.size) i++ // consume closing fence
                blocks.add(MdBlock.Code(sb.toString().trimEnd('\n')))
                continue
            }

            headingRegex.containsMatchIn(trimmed) -> {
                flushPara()
                val level = trimmed.takeWhile { it == '#' }.length
                blocks.add(MdBlock.Heading(level, trimmed.drop(level).trim()))
            }

            bulletRegex.containsMatchIn(trimmed) -> {
                flushPara()
                val items = mutableListOf<String>()
                while (i < lines.size && bulletRegex.containsMatchIn(lines[i].trim())) {
                    items.add(lines[i].trim().replaceFirst(bulletRegex, ""))
                    i++
                }
                blocks.add(MdBlock.Bullets(items))
                continue
            }

            orderedRegex.containsMatchIn(trimmed) -> {
                flushPara()
                val items = mutableListOf<String>()
                while (i < lines.size && orderedRegex.containsMatchIn(lines[i].trim())) {
                    items.add(lines[i].trim().replaceFirst(orderedRegex, ""))
                    i++
                }
                blocks.add(MdBlock.Ordered(items))
                continue
            }

            trimmed.startsWith(">") -> {
                flushPara()
                val sb = StringBuilder()
                while (i < lines.size && lines[i].trim().startsWith(">")) {
                    sb.append(lines[i].trim().removePrefix(">").trim()).append(' ')
                    i++
                }
                blocks.add(MdBlock.Quote(sb.toString().trim()))
                continue
            }

            trimmed.isEmpty() -> flushPara()

            else -> {
                if (para.isNotEmpty()) para.append(' ')
                para.append(trimmed)
            }
        }
        i++
    }
    flushPara()
    return blocks
}

private val inlinePatterns = listOf(
    "code" to Regex("`([^`]+)`"),
    "bold" to Regex("\\*\\*([^*]+)\\*\\*|__([^_]+)__"),
    "italic" to Regex("\\*([^*]+)\\*|_([^_]+)_"),
    "link" to Regex("\\[([^\\]]+)\\]\\(([^)]+)\\)"),
)

private fun annotateInline(text: String, codeBg: Color, accent: Color): AnnotatedString =
    buildAnnotatedString {
        var pos = 0
        while (pos < text.length) {
            var best: MatchResult? = null
            var bestType: String? = null
            for ((type, rx) in inlinePatterns) {
                val m = rx.find(text, pos) ?: continue
                if (best == null || m.range.first < best!!.range.first) {
                    best = m
                    bestType = type
                }
            }
            val match = best
            if (match == null) {
                append(text.substring(pos))
                break
            }
            if (match.range.first > pos) append(text.substring(pos, match.range.first))
            when (bestType) {
                "code" -> withStyle(
                    SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg),
                ) { append(match.groupValues[1]) }

                "bold" -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(firstNonEmptyGroup(match))
                }

                "italic" -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    append(firstNonEmptyGroup(match))
                }

                "link" -> withStyle(SpanStyle(color = accent)) {
                    append(match.groupValues[1])
                }

                else -> append(match.value)
            }
            pos = match.range.last + 1
        }
    }

private fun firstNonEmptyGroup(match: MatchResult): String =
    match.groupValues.drop(1).firstOrNull { it.isNotEmpty() } ?: match.value

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun MarkdownTextPreview() {
    PrepareItTheme {
        MarkdownText(
            markdown = """
                # Kotlin coroutines
                A **coroutine** is a *lightweight* thread you can `suspend` and resume.

                Key points:
                - Structured concurrency
                - Non-blocking `delay()`
                1. Launch a scope
                2. Call a suspend function

                > Prefer `Dispatchers.IO` for disk work.

                ```
                suspend fun load() = withContext(Dispatchers.IO) { read() }
                ```
            """.trimIndent(),
            modifier = Modifier.padding(16.dp),
        )
    }
}
