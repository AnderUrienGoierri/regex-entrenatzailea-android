package com.example.regexentrenatzailea.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regexentrenatzailea.data.ExerciseRepository
import com.example.regexentrenatzailea.data.ProgressStore
import com.example.regexentrenatzailea.engine.CaseResult
import com.example.regexentrenatzailea.engine.RegexEngine
import com.example.regexentrenatzailea.engine.RegexFlags
import com.example.regexentrenatzailea.model.Exercise
import com.example.regexentrenatzailea.model.ExerciseType
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.ui.components.ExerciseTypeBadge
import com.example.regexentrenatzailea.ui.components.HighlightedRangesText
import com.example.regexentrenatzailea.ui.components.HighlightedText
import com.example.regexentrenatzailea.ui.components.InlineCodePill
import com.example.regexentrenatzailea.ui.components.QuickSymbolBar
import com.example.regexentrenatzailea.ui.components.RegexCodePill
import com.example.regexentrenatzailea.ui.components.RegexInputBar
import com.example.regexentrenatzailea.ui.components.highlightRegex

@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    isCompleted: Boolean,
    progressStore: ProgressStore,
    onMarkCompleted: (String, Boolean) -> Unit,
    onNavigateExercise: (String) -> Unit,
    onOpenInPlayground: (pattern: String, text: String, flags: String) -> Unit
) {
    val c = LocalAppColors.current
    val all = ExerciseRepository.allExercises
    val currentIdx = remember(exercise.id) { all.indexOfFirst { it.id == exercise.id } }
    val prevExercise = if (currentIdx > 0) all[currentIdx - 1] else null
    val nextExercise = if (currentIdx >= 0 && currentIdx < all.lastIndex) all[currentIdx + 1] else null

    var userPattern by remember(exercise.id) {
        mutableStateOf(progressStore.getUserPattern(exercise.id) ?: exercise.initialPattern)
    }
    var userReplacement by remember(exercise.id) { mutableStateOf("") }
    var flags by remember(exercise.id) {
        mutableStateOf(
            RegexFlags(
                global = exercise.initialGlobal,
                multiline = exercise.initialMultiline,
                ignoreCase = exercise.initialIgnoreCase
            )
        )
    }
    var showHint by remember(exercise.id) { mutableStateOf(false) }
    var showSolution by remember(exercise.id) { mutableStateOf(false) }
    var selectedBoolChoice by remember(exercise.id) { mutableStateOf<Boolean?>(null) }

    val checkResult = remember(exercise.id, userPattern, userReplacement, flags) {
        RegexEngine.checkExercise(exercise, userPattern, userReplacement, flags)
    }

    LaunchedEffect(userPattern) {
        if (userPattern != exercise.initialPattern) {
            progressStore.saveUserPattern(exercise.id, userPattern)
        }
    }
    LaunchedEffect(checkResult.allPassed) {
        if (checkResult.allPassed && exercise.type != ExerciseType.IRAKURRI && exercise.type != ExerciseType.BAI_EZ && !isCompleted) {
            onMarkCompleted(exercise.id, true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isCompleted) c.matchGreen.copy(alpha = 0.55f) else c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${exercise.displayNumber}. ${exercise.sectionTitle}",
                            color = c.accentBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        ExerciseTypeBadge(exercise.type)
                    }
                    if (isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = c.matchGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Ebatzita",
                                color = c.matchGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = exercise.prompt.replace("`", ""),
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp
                )
            }
        }

        if (exercise.type == ExerciseType.BAI_EZ) {
            // Interactive BAI ala EZ? quiz card (Berotzea)
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, c.accentBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("REGEXA:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    RegexCodePill(regex = exercise.solutionRegex)
                    Text("TESTUA:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    if (selectedBoolChoice != null && exercise.expectedBoolAnswer == true && exercise.testText != null) {
                        HighlightedText(
                            text = exercise.testText,
                            matches = checkResult.evalResult?.matches ?: emptyList()
                        )
                    } else {
                        InlineCodePill(code = exercise.testText ?: "", color = c.textPrimary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                selectedBoolChoice = true
                                if (exercise.expectedBoolAnswer == true && !isCompleted) {
                                    onMarkCompleted(exercise.id, true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.matchGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✓ BAI, bat dator", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                selectedBoolChoice = false
                                if (exercise.expectedBoolAnswer == false && !isCompleted) {
                                    onMarkCompleted(exercise.id, true)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.errorRed,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("✗ EZ, ez dator", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (selectedBoolChoice != null) {
                        val isRight = selectedBoolChoice == exercise.expectedBoolAnswer
                        Surface(
                            color = if (isRight) c.matchGreenBg else c.errorRedBg,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isRight) c.matchGreen else c.errorRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isRight) "ZUZENA!" else "OKERRA! Saiatu ulertzen zergatik:",
                                    color = if (isRight) c.matchGreen else c.errorRed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = exercise.theoryExplanation,
                                    color = c.textPrimary,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (exercise.type == ExerciseType.GOLFA && exercise.golfParLength != null) {
                val len = userPattern.length
                val par = exercise.golfParLength
                val underPar = checkResult.allPassed && len <= par
                Surface(
                    color = if (underPar) c.matchGreenBg else c.warnAmber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (underPar) c.matchGreen else c.warnAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (underPar) "Bikain! Golf Par lortuta!" else "Regex Golfa · Ahalik eta laburrena!",
                            color = if (underPar) c.matchGreen else c.warnAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = "$len kar. (Par ≤ $par)",
                            color = if (underPar) c.matchGreen else c.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }

            RegexInputBar(
                pattern = userPattern,
                onPatternChange = { userPattern = it },
                flags = flags,
                onFlagsChange = { flags = it },
                isValid = checkResult.isValidPattern,
                errorMessage = checkResult.errorMessage
            )

            QuickSymbolBar(onInsert = { sym -> userPattern += sym })
        }

        if (exercise.type == ExerciseType.ORDEZKATU) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "ORDEZKAPEN-TESTUA (adib. $3/$2/$1)",
                        color = c.warnAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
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
                        if (userReplacement.isEmpty()) {
                            Text(
                                text = "Idatzi ordezkapena (adib. $2 $1)...",
                                color = c.textSecondary.copy(alpha = 0.6f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = userReplacement,
                            onValueChange = { userReplacement = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = c.warnAmber,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(c.warnAmber),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (userPattern.isNotBlank() && checkResult.isValidPattern && exercise.type != ExerciseType.IRAKURRI && exercise.type != ExerciseType.BAI_EZ) {
            val bannerColor = if (checkResult.allPassed) c.matchGreen else c.warnAmber
            val bannerBg = if (checkResult.allPassed) c.matchGreenBg else c.warnAmber.copy(alpha = 0.12f)
            Surface(
                color = bannerBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = checkResult.statusMessage,
                    color = bannerColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        if (exercise.baiCases.isNotEmpty() || exercise.ezCases.isNotEmpty()) {
            val baiList = if (checkResult.baiResults.isNotEmpty()) checkResult.baiResults
            else exercise.baiCases.map { CaseResult(it, true, false, false, emptyList()) }
            val ezList = if (checkResult.ezResults.isNotEmpty()) checkResult.ezResults
            else exercise.ezCases.map { CaseResult(it, false, false, true, emptyList()) }

            CasesCard(
                title = "✓ Bai, bat etorri behar du",
                titleColor = c.matchGreen,
                cases = baiList,
                showStatus = userPattern.isNotBlank() && checkResult.isValidPattern,
                isBai = true
            )

            CasesCard(
                title = "✗ Ez, baztertu behar du",
                titleColor = c.errorRed,
                cases = ezList,
                showStatus = userPattern.isNotBlank() && checkResult.isValidPattern,
                isBai = false
            )
        }

        if (exercise.testText != null && exercise.type != ExerciseType.BAI_EZ) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "PROBA-TESTUA",
                        color = c.accentCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    val matches = checkResult.evalResult?.matches ?: emptyList()
                    HighlightedText(text = exercise.testText, matches = matches)

                    if (exercise.type == ExerciseType.ORDEZKATU) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = c.border)
                        Spacer(Modifier.height(8.dp))
                        Text("Ordezkapenaren emaitza:", color = c.textSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = checkResult.evalResult?.replacedText ?: exercise.testText,
                            color = if (checkResult.allPassed) c.matchGreen else c.warnAmber,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    } else if (matches.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = c.border)
                        Spacer(Modifier.height(8.dp))
                        Text("Bat-etortzeak (${matches.size}):", color = c.textSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        matches.forEach { m ->
                            Text(
                                text = "Match ${m.matchNumber}: ${m.value}",
                                color = c.accentBlue,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            m.groups.forEach { g ->
                                val gLabel = if (g.name != null) "${g.name} ($${g.index})" else "Group ${g.index} ($${g.index})"
                                Text(
                                    text = "   ↳ $gLabel = ${g.value ?: "null"}",
                                    color = c.groupPurple,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (exercise.type == ExerciseType.IRAKURRI) {
            Button(
                onClick = { onMarkCompleted(exercise.id, !isCompleted) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) c.surfaceElevated else c.matchGreen,
                    contentColor = if (isCompleted) c.textPrimary else Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isCompleted) "Ebatzita bezala markatuta (kendu)" else "Ulertu dut! Markatu ebatzita bezala",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showHint = !showHint },
                border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.warnAmber),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Pista", fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = { showSolution = !showSolution },
                border = BorderStroke(1.dp, c.accentBlue),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentBlue),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (showSolution) "Ezkutatu" else "Ebazpena", fontSize = 13.sp)
            }
        }

        AnimatedVisibility(visible = showHint) {
            Surface(
                color = c.warnAmber.copy(alpha = if (c.isDark) 0.10f else 0.08f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Pista (${exercise.theoryRule})",
                        color = c.warnAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = exercise.hint,
                        color = c.textPrimary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }

        AnimatedVisibility(visible = showSolution) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.accentBlue.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "EBAZPEN OFIZIALA ETA TEORIA",
                        color = c.accentBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))

                    if (exercise.expectedAnswerText != null) {
                        Text(
                            text = "Erantzuna: ${exercise.expectedAnswerText}",
                            color = c.matchGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RegexCodePill(regex = exercise.solutionRegex)
                        if (exercise.solutionReplacement != null) {
                            Text("→", color = c.textSecondary)
                            InlineCodePill(code = exercise.solutionReplacement, color = c.warnAmber)
                        }
                    }

                    if (!exercise.alternativeRegex.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Beste aukera: ", color = c.textSecondary, fontSize = 12.sp)
                            Text(
                                text = highlightRegex(exercise.alternativeRegex, c),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = exercise.theoryRule,
                        color = c.groupPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = exercise.theoryExplanation,
                        color = c.textPrimary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                userPattern = exercise.solutionRegex
                                if (exercise.solutionReplacement != null) {
                                    userReplacement = exercise.solutionReplacement
                                }
                                if (exercise.id == "ex_30") {
                                    flags = flags.copy(ignoreCase = true)
                                }
                            },
                            border = BorderStroke(1.dp, c.matchGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.matchGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Kargatu ebazpena", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val combinedText = exercise.testText
                                    ?: (exercise.baiCases + exercise.ezCases).joinToString("\n")
                                onOpenInPlayground(
                                    userPattern.ifBlank { exercise.solutionRegex },
                                    combinedText,
                                    flags.toFlagString()
                                )
                            },
                            border = BorderStroke(1.dp, c.accentCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentCyan),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Regex101-en", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (prevExercise != null) {
                OutlinedButton(
                    onClick = { onNavigateExercise(prevExercise.id) },
                    border = BorderStroke(1.dp, c.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = c.textPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Aurrekoa (${prevExercise.displayNumber})", fontSize = 13.sp)
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            if (nextExercise != null) {
                Button(
                    onClick = { onNavigateExercise(nextExercise.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.accentBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hurrengoa (${nextExercise.displayNumber})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CasesCard(
    title: String,
    titleColor: Color,
    cases: List<CaseResult>,
    showStatus: Boolean,
    isBai: Boolean
) {
    val c = LocalAppColors.current
    Surface(
        color = c.surface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, titleColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                color = titleColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
            Spacer(Modifier.height(6.dp))
            cases.forEachIndexed { idx, item ->
                if (idx > 0) {
                    HorizontalDivider(
                        color = c.border.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                !showStatus -> c.bg
                                item.passed -> c.matchGreenBg
                                else -> c.errorRedBg
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HighlightedRangesText(
                        text = item.text,
                        ranges = item.matchRanges,
                        highlightColor = if (isBai) c.matchHighlightGreen else c.matchHighlightRed,
                        modifier = Modifier.weight(1f)
                    )
                    if (showStatus) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (item.passed) Icons.Default.CheckCircle else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (item.passed) c.matchGreen else c.errorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
