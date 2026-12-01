package com.example.regexentrenatzailea.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.regexentrenatzailea.theme.AppColors

/**
 * Syntax-highlights a regex expression by token category:
 * - Anchors (^, $, \b, \B): synAnchor (Red)
 * - Character classes ([...], \d, \w, \s, \D, \W, \S, .): synClass (Blue)
 * - Quantifiers (*, +, ?, *?, +?, {n,m}): synQuantifier (Green)
 * - Groups & Lookarounds ((, ), (?:, (?=, (?!, (?<=, (?<!, (?<name>): synGroup (Purple)
 * - Alternation & Escapes (|, \., \+, \1): synOperator (Amber/Orange)
 * - Literals: synLiteral
 */
fun highlightRegex(pattern: String, colors: AppColors): AnnotatedString {
    return buildAnnotatedString {
        append(pattern)
        var i = 0
        while (i < pattern.length) {
            val c = pattern[i]
            when {
                c == '^' || c == '$' -> {
                    addStyle(SpanStyle(color = colors.synAnchor, fontWeight = FontWeight.Bold), i, i + 1)
                    i++
                }
                c == '.' -> {
                    addStyle(SpanStyle(color = colors.synClass, fontWeight = FontWeight.Bold), i, i + 1)
                    i++
                }
                c == '|' -> {
                    addStyle(SpanStyle(color = colors.synOperator, fontWeight = FontWeight.Bold), i, i + 1)
                    i++
                }
                c == '\\' && i + 1 < pattern.length -> {
                    val next = pattern[i + 1]
                    val col = when (next) {
                        'b', 'B' -> colors.synAnchor
                        'd', 'D', 'w', 'W', 's', 'S' -> colors.synClass
                        else -> colors.synOperator
                    }
                    addStyle(SpanStyle(color = col, fontWeight = FontWeight.Bold), i, i + 2)
                    i += 2
                }
                c == '[' -> {
                    var j = i + 1
                    while (j < pattern.length) {
                        if (pattern[j] == '\\') { j += 2; continue }
                        if (pattern[j] == ']') break
                        j++
                    }
                    val endIdx = if (j < pattern.length) j + 1 else pattern.length
                    addStyle(SpanStyle(color = colors.synClass, fontWeight = FontWeight.Bold), i, endIdx)
                    // Highlight negation ^ inside [^...]
                    if (i + 1 < endIdx && pattern[i + 1] == '^') {
                        addStyle(SpanStyle(color = colors.synAnchor, fontWeight = FontWeight.ExtraBold), i + 1, i + 2)
                    }
                    i = endIdx
                }
                c == '{' -> {
                    val endBrace = pattern.indexOf('}', i)
                    if (endBrace != -1) {
                        addStyle(SpanStyle(color = colors.synQuantifier, fontWeight = FontWeight.Bold), i, endBrace + 1)
                        i = endBrace + 1
                    } else {
                        addStyle(SpanStyle(color = colors.synLiteral), i, i + 1)
                        i++
                    }
                }
                c == '*' || c == '+' || c == '?' -> {
                    val endIdx = if (i + 1 < pattern.length && pattern[i + 1] == '?') i + 2 else i + 1
                    addStyle(SpanStyle(color = colors.synQuantifier, fontWeight = FontWeight.Bold), i, endIdx)
                    i = endIdx
                }
                c == '(' -> {
                    val rest = pattern.substring(i)
                    val len = when {
                        rest.startsWith("(?<=") || rest.startsWith("(?<!") -> 4
                        rest.startsWith("(?:") || rest.startsWith("(?=") || rest.startsWith("(?!") -> 3
                        rest.startsWith("(?<") -> {
                            val close = rest.indexOf('>')
                            if (close > 3) close + 1 else 1
                        }
                        else -> 1
                    }
                    addStyle(SpanStyle(color = colors.synGroup, fontWeight = FontWeight.Bold), i, i + len)
                    i += len
                }
                c == ')' -> {
                    addStyle(SpanStyle(color = colors.synGroup, fontWeight = FontWeight.Bold), i, i + 1)
                    i++
                }
                else -> {
                    addStyle(SpanStyle(color = colors.synLiteral), i, i + 1)
                    i++
                }
            }
        }
    }
}

class RegexVisualTransformation(private val colors: AppColors) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = highlightRegex(text.text, colors),
            offsetMapping = OffsetMapping.Identity
        )
    }
}
