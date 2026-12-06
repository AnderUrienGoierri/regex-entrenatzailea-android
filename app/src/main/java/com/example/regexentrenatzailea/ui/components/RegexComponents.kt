package com.example.regexentrenatzailea.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regexentrenatzailea.engine.MatchInfo
import com.example.regexentrenatzailea.engine.RegexFlags
import com.example.regexentrenatzailea.model.ExerciseType
import com.example.regexentrenatzailea.theme.LocalAppColors

@Composable
fun RegexInputBar(
    pattern: String,
    onPatternChange: (String) -> Unit,
    flags: RegexFlags,
    onFlagsChange: (RegexFlags) -> Unit,
    isValid: Boolean,
    errorMessage: String? = null,
    placeholder: String = "Idatzi hemen adierazpena",
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    val visualTransformation = remember(c) { RegexVisualTransformation(c) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(c.surface)
                .border(
                    width = 1.5.dp,
                    color = if (isValid) c.border else c.errorRed,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "/",
                color = c.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (pattern.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = c.textSecondary.copy(alpha = 0.6f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = pattern,
                    onValueChange = onPatternChange,
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    textStyle = TextStyle(
                        color = c.synLiteral,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    cursorBrush = SolidColor(c.accentBlue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (pattern.isNotEmpty()) {
                IconButton(
                    onClick = { onPatternChange("") },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Garbitu",
                        tint = c.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "/",
                color = c.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            FlagChip("g", flags.global) { onFlagsChange(flags.copy(global = !flags.global)) }
            Spacer(Modifier.width(4.dp))
            FlagChip("m", flags.multiline) { onFlagsChange(flags.copy(multiline = !flags.multiline)) }
            Spacer(Modifier.width(4.dp))
            FlagChip("i", flags.ignoreCase) { onFlagsChange(flags.copy(ignoreCase = !flags.ignoreCase)) }
        }
        if (!isValid && !errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Sintaxi errorea: $errorMessage",
                color = c.errorRed,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun FlagChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val c = LocalAppColors.current
    Surface(
        color = if (active) c.matchGreen.copy(alpha = 0.2f) else c.bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (active) c.matchGreen else c.border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (active) c.matchGreen else c.textSecondary,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun QuickSymbolBar(
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    val symbols = listOf(
        "^" to c.synAnchor,
        "$" to c.synAnchor,
        """\b""" to c.synAnchor,
        """\d""" to c.synClass,
        """\w""" to c.synClass,
        """\s""" to c.synClass,
        "[ ]" to c.synClass,
        "( )" to c.synGroup,
        "{ }" to c.synQuantifier,
        "+" to c.synQuantifier,
        "*" to c.synQuantifier,
        "?" to c.synQuantifier,
        ".*?" to c.synQuantifier,
        "|" to c.synOperator,
        """\""" to c.synOperator,
        "(?:)" to c.synGroup,
        "(?=)" to c.synGroup,
        "(?<=)" to c.synGroup
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        symbols.forEach { (sym, symColor) ->
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(7.dp),
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.clickable { onInsert(sym) }
            ) {
                Text(
                    text = sym,
                    color = symColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun RegexColorLegend(modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    val items = listOf(
        "^$" to "Aingurak" to c.synAnchor,
        "\\d[]" to "Klaseak" to c.synClass,
        "+*?" to "Kuantif." to c.synQuantifier,
        "( )" to "Taldeak" to c.synGroup,
        "|\\." to "Edo/Ihes" to c.synOperator
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (pair, col) ->
            val (sym, label) = pair
            Surface(
                color = col.copy(alpha = if (c.isDark) 0.14f else 0.10f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, col.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sym,
                        color = col,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = label,
                        color = c.textSecondary,
                        fontSize = 10.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HighlightedText(
    text: String,
    matches: List<MatchInfo>,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    val annotated = buildAnnotatedString {
        append(text)
        matches.forEachIndexed { idx, m ->
            if (m.start >= 0 && m.end <= text.length && m.start < m.end) {
                addStyle(
                    style = SpanStyle(
                        background = if (idx % 2 == 0) c.matchHighlightA else c.matchHighlightB,
                        color = if (c.isDark) Color.White else Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold
                    ),
                    start = m.start,
                    end = m.end
                )
            }
        }
    }
    Text(
        text = annotated,
        color = c.textPrimary,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        modifier = modifier
    )
}

@Composable
fun HighlightedRangesText(
    text: String,
    ranges: List<IntRange>,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    val annotated = buildAnnotatedString {
        append(text)
        ranges.forEach { r ->
            val start = r.first.coerceIn(0, text.length)
            val end = (r.last + 1).coerceIn(start, text.length)
            if (start < end) {
                addStyle(
                    style = SpanStyle(
                        background = highlightColor,
                        color = if (c.isDark) Color.White else Color(0xFF0F172A),
                        fontWeight = FontWeight.Bold
                    ),
                    start = start,
                    end = end
                )
            }
        }
    }
    Text(
        text = annotated,
        color = c.textPrimary,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        modifier = modifier
    )
}

@Composable
fun ExerciseTypeBadge(type: ExerciseType) {
    val c = LocalAppColors.current
    val color = when (type) {
        ExerciseType.IDATZI -> c.accentBlue
        ExerciseType.IRAKURRI -> c.accentCyan
        ExerciseType.ATERA -> c.groupPurple
        ExerciseType.ORDEZKATU -> c.warnAmber
        ExerciseType.AKATSA -> c.errorRed
        ExerciseType.BAI_EZ -> c.matchGreen
        ExerciseType.GOLFA -> c.warnAmber
    }
    Surface(
        color = color.copy(alpha = if (c.isDark) 0.16f else 0.12f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = type.label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun RegexCodePill(
    regex: String,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    val highlighted = remember(regex, c) { highlightRegex(regex, c) }
    Surface(
        color = c.bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, c.border),
        modifier = modifier
    ) {
        Text(
            text = highlighted,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.5.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun InlineCodePill(
    code: String,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    Surface(
        color = c.bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, c.border),
        modifier = modifier
    ) {
        Text(
            text = code,
            color = color ?: c.codePink,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
