package com.example.regexentrenatzailea.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regexentrenatzailea.engine.RegexEngine
import com.example.regexentrenatzailea.engine.RegexFlags
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.ui.components.HighlightedText
import com.example.regexentrenatzailea.ui.components.QuickSymbolBar
import com.example.regexentrenatzailea.ui.components.RegexColorLegend
import com.example.regexentrenatzailea.ui.components.RegexInputBar
import com.example.regexentrenatzailea.ui.components.highlightRegex

@Composable
fun PlaygroundScreen(
    pattern: String,
    onPatternChange: (String) -> Unit,
    testText: String,
    onTestTextChange: (String) -> Unit,
    flags: RegexFlags,
    onFlagsChange: (RegexFlags) -> Unit
) {
    val c = LocalAppColors.current
    var substitutionMode by remember { mutableStateOf(false) }
    var replacement by remember { mutableStateOf("$3/$2/$1") }

    val eval = remember(pattern, testText, flags, substitutionMode, replacement) {
        RegexEngine.evaluate(
            pattern = pattern,
            text = testText,
            flags = flags,
            replacement = if (substitutionMode) replacement else null
        )
    }
    val tokens = remember(pattern) { RegexEngine.explainTokens(pattern) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModeTab(
                label = "Bat-etortzea (Match)",
                selected = !substitutionMode,
                onClick = { substitutionMode = false },
                modifier = Modifier.weight(1f)
            )
            ModeTab(
                label = "Ordezkapena (Subst.)",
                selected = substitutionMode,
                onClick = { substitutionMode = true },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PresetChip("Emailak") {
                onPatternChange("""[\w.+-]+@[\w-]+\.\w+""")
                onTestTextChange("Bezeroa: ane.etxe@gmail.com\nBulegoa: info@goierri.eus\nOharra: spam@")
            }
            PresetChip("Datak → ee/hh/uuuu") {
                onPatternChange("""(\d{4})-(\d{2})-(\d{2})""")
                onTestTextChange("2026-11-06\n2026-12-01")
                replacement = "$3/$2/$1"
                substitutionMode = true
            }
            PresetChip("Log taldeak") {
                onPatternChange("""^(?<data>\d{4}-\d{2}-\d{2})\s+(?<ordua>\d{2}:\d{2}:\d{2})\s+(?<maila>[A-Z]+)\s+\[(?<modulua>\w+)\]""")
                onTestTextChange("2026-11-06 09:15:32 ERROR [Auth] Login failed for user ander")
                substitutionMode = false
            }
            PresetChip("Pasahitza") {
                onPatternChange("""^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$""")
                onTestTextChange("Goierri2026\naB345678\ngoierri2026\nGoierri")
                substitutionMode = false
            }
        }

        Text(
            text = "ADIERAZPEN ERREGULARRA",
            color = c.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        RegexInputBar(
            pattern = pattern,
            onPatternChange = onPatternChange,
            flags = flags,
            onFlagsChange = onFlagsChange,
            isValid = eval.isValid,
            errorMessage = eval.errorMessage
        )
        RegexColorLegend()
        QuickSymbolBar(onInsert = { sym -> onPatternChange(pattern + sym) })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PROBA-TESTUA (TEST STRING)",
                color = c.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Surface(
                color = if (eval.matches.isNotEmpty()) c.matchGreen.copy(alpha = 0.16f) else c.surfaceElevated,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${eval.matches.size} bat-etortze",
                    color = if (eval.matches.isNotEmpty()) c.matchGreen else c.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            if (testText.isEmpty()) {
                Text(
                    text = "Idatzi hemen proba-testua...",
                    color = c.textSecondary.copy(alpha = 0.6f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = testText,
                onValueChange = onTestTextChange,
                textStyle = TextStyle(
                    color = c.textPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = SolidColor(c.accentBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
            )
        }

        if (testText.isNotEmpty()) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.accentBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "NABARMENDUTAKO EMAITZA",
                        color = c.accentBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    HighlightedText(text = testText, matches = eval.matches)
                }
            }
        }

        if (substitutionMode) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "ORDEZKAPENA (SUBSTITUTION)",
                        color = c.warnAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.bg)
                            .border(1.dp, c.border, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        BasicTextField(
                            value = replacement,
                            onValueChange = { replacement = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = c.warnAmber,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(c.warnAmber),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Emaitza:", color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = eval.replacedText ?: "",
                        color = c.matchGreen,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Surface(
            color = c.surface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "BAT-ETORTZE INFORMAZIOA",
                    color = c.accentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(8.dp))
                if (eval.matches.isEmpty()) {
                    Text("Ez dago bat-etortzerik.", color = c.textSecondary, fontSize = 13.sp)
                } else {
                    eval.matches.take(15).forEachIndexed { idx, m ->
                        if (idx > 0) {
                            HorizontalDivider(color = c.border, modifier = Modifier.padding(vertical = 6.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Match ${m.matchNumber}",
                                color = c.accentBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "  [${m.start}-${m.end}]  ",
                                color = c.textSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                            Text(
                                text = m.value,
                                color = c.textPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                        m.groups.forEach { g ->
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val gLabel = if (g.name != null) "Group ${g.index} (${g.name})" else "Group ${g.index} ($${g.index})"
                                Text(
                                    text = "$gLabel: ",
                                    color = c.groupPurple,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = g.value ?: "null",
                                    color = c.matchGreen,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (tokens.isNotEmpty()) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "AZALPENA (TOKENEZ TOKEN)",
                        color = c.groupPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    tokens.forEachIndexed { idx, tok ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = c.border.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 5.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                color = c.bg,
                                shape = RoundedCornerShape(5.dp),
                                border = BorderStroke(1.dp, c.border)
                            ) {
                                Text(
                                    text = highlightRegex(tok.token, c),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tok.title,
                                    color = c.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    text = tok.description,
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    Surface(
        color = if (selected) c.accentBlue.copy(alpha = 0.16f) else c.surface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) c.accentBlue else c.border),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                text = label,
                color = if (selected) c.accentBlue else c.textSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PresetChip(label: String, onClick: () -> Unit) {
    val c = LocalAppColors.current
    Surface(
        color = c.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = c.accentCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
