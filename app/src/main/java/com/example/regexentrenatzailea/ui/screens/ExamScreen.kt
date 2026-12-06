package com.example.regexentrenatzailea.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.regexentrenatzailea.data.ActiveExamSession
import com.example.regexentrenatzailea.data.ExamRepository
import com.example.regexentrenatzailea.data.ExamStats
import com.example.regexentrenatzailea.data.ProgressStore
import com.example.regexentrenatzailea.data.SavedExamAnswer
import com.example.regexentrenatzailea.engine.CaseResult
import com.example.regexentrenatzailea.engine.ExerciseCheckResult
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
import java.util.Locale

private enum class ExamPhase { MENU, RUNNING, FINISHED }

private data class ExamAnswerRecord(
    val exercise: Exercise,
    val userPattern: String,
    val passed: Boolean
)

@Composable
fun ExamScreen(
    progressStore: ProgressStore
) {
    var stats by remember { mutableStateOf(progressStore.getExamStats()) }
    var savedSession by remember { mutableStateOf(progressStore.getActiveExamSession()) }

    var phase by remember { mutableStateOf(ExamPhase.MENU) }
    var examTitle by remember { mutableStateOf("") }
    var questions by remember { mutableStateOf<List<Exercise>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var initialDraftPattern by remember { mutableStateOf("") }
    var initialDraftReplacement by remember { mutableStateOf("") }
    val answers = remember { mutableStateListOf<ExamAnswerRecord>() }

    fun persistSession(draftPat: String = "", draftRep: String = "") {
        val sess = ActiveExamSession(
            examTitle = examTitle,
            questionIds = questions.map { it.id },
            currentIndex = currentIndex,
            answers = answers.map { SavedExamAnswer(it.exercise.id, it.userPattern, it.passed) },
            draftPattern = draftPat,
            draftReplacement = draftRep
        )
        progressStore.saveActiveExamSession(sess)
        savedSession = sess
    }

    fun startExam(title: String, list: List<Exercise>) {
        if (list.isEmpty()) return
        examTitle = title
        questions = list
        currentIndex = 0
        initialDraftPattern = ""
        initialDraftReplacement = ""
        answers.clear()
        persistSession()
        phase = ExamPhase.RUNNING
    }

    fun resumeSavedSession() {
        val s = savedSession ?: return
        val restoredQuestions = s.questionIds.mapNotNull { ExamRepository.getAnyById(it) }
        if (restoredQuestions.isEmpty()) {
            progressStore.clearActiveExamSession()
            savedSession = null
            return
        }
        examTitle = s.examTitle
        questions = restoredQuestions
        currentIndex = s.currentIndex.coerceIn(0, restoredQuestions.lastIndex)
        initialDraftPattern = s.draftPattern
        initialDraftReplacement = s.draftReplacement
        answers.clear()
        s.answers.forEach { a ->
            ExamRepository.getAnyById(a.exerciseId)?.let { ex ->
                answers.add(ExamAnswerRecord(ex, a.userPattern, a.passed))
            }
        }
        phase = ExamPhase.RUNNING
    }

    when (phase) {
        ExamPhase.MENU -> ExamMenuView(
            stats = stats,
            savedSession = savedSession,
            onResumeSavedSession = { resumeSavedSession() },
            onDiscardSavedSession = {
                progressStore.clearActiveExamSession()
                savedSession = null
            },
            onStartClassExam = {
                startExam("Azterketa Klasean", ExamRepository.generateClassExam(12))
            },
            onStartSession2Exam = {
                startExam("Regex Masters (2. Saioa)", ExamRepository.generateSession2Exam(12))
            },
            onStartNewExam = {
                startExam("Azterketa Berria (A1–A15)", ExamRepository.generateNewExam(10))
            },
            onStartMixedExam = {
                startExam("Azterketa Osoa", ExamRepository.generateMixedExam(15))
            },
            onStartRetryExam = {
                val retryList = ExamRepository.generateRetryExam(stats.failedIds)
                startExam("Huts egindakoak errepikatzen", retryList)
            }
        )

        ExamPhase.RUNNING -> {
            val currentEx = questions.getOrNull(currentIndex)
            if (currentEx == null) {
                phase = ExamPhase.MENU
            } else {
                ExamQuestionView(
                    examTitle = examTitle,
                    exercise = currentEx,
                    questionNumber = currentIndex + 1,
                    totalQuestions = questions.size,
                    currentScore = answers.count { it.passed },
                    savedDraftPattern = initialDraftPattern,
                    savedDraftReplacement = initialDraftReplacement,
                    onDraftChanged = { pat, rep ->
                        persistSession(draftPat = pat, draftRep = rep)
                    },
                    onAnswerSubmitted = { userPat, passed ->
                        answers.add(ExamAnswerRecord(currentEx, userPat, passed))
                        stats = progressStore.recordExamAnswer(currentEx.id, passed)
                        persistSession(draftPat = userPat, draftRep = "")
                    },
                    onNext = {
                        initialDraftPattern = ""
                        initialDraftReplacement = ""
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                            persistSession()
                        } else {
                            val scoreTen = if (questions.isEmpty()) 0f
                            else (answers.count { it.passed } * 10f) / questions.size
                            stats = progressStore.recordExamFinished(scoreTen)
                            progressStore.clearActiveExamSession()
                            savedSession = null
                            phase = ExamPhase.FINISHED
                        }
                    },
                    onPauseAndExit = {
                        // Session is already persisted! User can resume later from exact point
                        phase = ExamPhase.MENU
                    }
                )
            }
        }

        ExamPhase.FINISHED -> ExamResultView(
            examTitle = examTitle,
            answers = answers.toList(),
            stats = stats,
            onRetryFailedInThisExam = {
                val failedHere = answers.filter { !it.passed }.map { it.exercise }.shuffled()
                if (failedHere.isNotEmpty()) {
                    startExam("Huts egindakoak errepikatzen", failedHere)
                }
            },
            onRetryAllFailed = {
                val retryList = ExamRepository.generateRetryExam(stats.failedIds)
                if (retryList.isNotEmpty()) {
                    startExam("Huts egindakoak errepikatzen", retryList)
                }
            },
            onBackToMenu = { phase = ExamPhase.MENU }
        )
    }
}

@Composable
private fun ExamMenuView(
    stats: ExamStats,
    savedSession: ActiveExamSession?,
    onResumeSavedSession: () -> Unit,
    onDiscardSavedSession: () -> Unit,
    onStartClassExam: () -> Unit,
    onStartSession2Exam: () -> Unit,
    onStartNewExam: () -> Unit,
    onStartMixedExam: () -> Unit,
    onStartRetryExam: () -> Unit
) {
    val c = LocalAppColors.current
    val totalInteractivePool = remember {
        ExamRepository.allPool.count { it.type != ExerciseType.IRAKURRI }
    }
    val masteryRatio = if (totalInteractivePool > 0) {
        (stats.masteredIds.size.toFloat() / totalInteractivePool).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Resume Unfinished Exam Banner (persists across app restarts!)
        if (savedSession != null) {
            Surface(
                color = c.accentBlue.copy(alpha = if (c.isDark) 0.16f else 0.10f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, c.accentBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Abian dagoen azterketa gordeta",
                        color = c.accentBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${savedSession.examTitle} · ${savedSession.currentIndex + 1}/${savedSession.questionIds.size} galderan · Puntuak: ${savedSession.currentScore}",
                        color = c.textPrimary,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onResumeSavedSession,
                            colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Jarraitu azken puntutik", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = onDiscardSavedSession,
                            border = BorderStroke(1.dp, c.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.textSecondary)
                        ) {
                            Text("Utzi", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Level, Stats & Cumulative Mastery Card
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, c.accentBlue.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = c.warnAmber,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "ZURE MAILA",
                            color = c.textSecondary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = stats.levelTitle,
                            color = c.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox(
                        label = "Nota onena",
                        value = String.format(Locale.US, "%.1f/10", stats.bestScoreTen),
                        accent = c.matchGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        label = "Zehaztasuna",
                        value = "${stats.accuracyPercent}%",
                        accent = c.accentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        label = "Azterketak",
                        value = "${stats.examsTaken}",
                        accent = c.groupPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Entrenamendu osoa (menperatutakoak)",
                        color = c.textSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${stats.masteredIds.size} / $totalInteractivePool",
                        color = c.matchGreen,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { masteryRatio },
                    color = c.matchGreen,
                    trackColor = c.surfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Mistake Retry Queue Card
        if (stats.failedIds.isNotEmpty()) {
            Surface(
                color = c.errorRedBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, c.errorRed.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Huts egindakoak errepikatu (${stats.failedIds.size})",
                        color = c.errorRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Entrenatu bakarrik huts egin dituzun ariketak. Ondo egitean zerrendatik kenduko dira, 0 geratu arte!",
                        color = c.textPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onStartRetryExam,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.errorRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Errepikatu ${stats.failedIds.size} ariketak", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (stats.examsTaken > 0) {
            Surface(
                color = c.matchGreenBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, c.matchGreen.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = c.matchGreen)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Ez daukazu huts egindako ariketarik! Guztia kontrolatuta daukazu.",
                        color = c.matchGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Text(
            text = "AUKERATU AZTERKETA MODUA",
            color = c.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )

        ExamModeCard(
            title = "Regex Masters (2. Saioa)",
            badge = "12 galdera",
            badgeColor = c.warnAmber,
            description = "2. saioko lehiaketa-formatua: Berotzea (Bai ala Ez?), Eraiki, Regex Golfa (laburrena), Ehizatu akatsa eta Finala (NAN+AIZ).",
            onStart = onStartSession2Exam
        )

        ExamModeCard(
            title = "Azterketa Klasean",
            badge = "12 galdera",
            badgeColor = c.accentBlue,
            description = "Klaseko eta etxerako ariketen (1–35, G1–G12 eta E1–E8) hautaketa ausazkoa, pistarik gabe eta puntuazioarekin.",
            onStart = onStartClassExam
        )

        ExamModeCard(
            title = "Azterketa Berria (A1–A15)",
            badge = "10 galdera berri",
            badgeColor = c.groupPurple,
            description = "15 ariketa berri-berri zure maila benetan probatzeko: HEX koloreak, NIE, MAC, URL, SSH log, txartela ezkutatzea, HTML href, lookbehind...",
            onStart = onStartNewExam
        )

        ExamModeCard(
            title = "Azterketa Osoa (Simulakroa)",
            badge = "15 galdera",
            badgeColor = c.matchGreen,
            description = "Klaseko, etxerako, 2. saioko eta azterketa berriko ariketak nahastuta (98 ariketako poltsatik). Entrenamendu osoena!",
            onStart = onStartMixedExam
        )
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalAppColors.current
    Surface(
        color = c.bg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, c.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 15.sp
            )
            Text(
                text = label,
                color = c.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ExamModeCard(
    title: String,
    badge: String,
    badgeColor: Color,
    description: String,
    onStart: () -> Unit
) {
    val c = LocalAppColors.current
    Surface(
        color = c.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, c.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = c.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = badge,
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                color = c.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = badgeColor,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Hasi azterketa", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExamQuestionView(
    examTitle: String,
    exercise: Exercise,
    questionNumber: Int,
    totalQuestions: Int,
    currentScore: Int,
    savedDraftPattern: String,
    savedDraftReplacement: String,
    onDraftChanged: (String, String) -> Unit,
    onAnswerSubmitted: (userPattern: String, passed: Boolean) -> Unit,
    onNext: () -> Unit,
    onPauseAndExit: () -> Unit
) {
    val c = LocalAppColors.current

    var userPattern by remember(exercise.id, questionNumber) {
        mutableStateOf(savedDraftPattern.ifEmpty { exercise.initialPattern })
    }
    var userReplacement by remember(exercise.id, questionNumber) {
        mutableStateOf(savedDraftReplacement)
    }
    var flags by remember(exercise.id, questionNumber) {
        mutableStateOf(
            RegexFlags(
                global = exercise.initialGlobal,
                multiline = exercise.initialMultiline,
                ignoreCase = exercise.initialIgnoreCase
            )
        )
    }
    var submittedResult by remember(exercise.id, questionNumber) { mutableStateOf<ExerciseCheckResult?>(null) }
    val isSubmitted = submittedResult != null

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
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$examTitle · $questionNumber/$totalQuestions",
                        color = c.accentBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Puntuak: $currentScore",
                            color = c.matchGreen,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onPauseAndExit,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            border = BorderStroke(1.dp, c.border),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Gorde", fontSize = 11.sp, color = c.textSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { questionNumber.toFloat() / totalQuestions },
                    color = c.accentBlue,
                    trackColor = c.surfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        Surface(
            color = c.surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${exercise.displayNumber}. ${exercise.sectionTitle}",
                        color = c.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    ExerciseTypeBadge(exercise.type)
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
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.accentBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("REGEXA:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    RegexCodePill(regex = exercise.solutionRegex)
                    Text("TESTUA:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    InlineCodePill(code = exercise.testText ?: "", color = c.textPrimary)
                }
            }
        } else {
            if (exercise.type == ExerciseType.GOLFA && exercise.golfParLength != null) {
                Surface(
                    color = c.warnAmber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Regex Golfa · Ahalik eta laburrena!", color = c.warnAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${userPattern.length} kar. (Par ≤ ${exercise.golfParLength})", color = c.textPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            RegexInputBar(
                pattern = userPattern,
                onPatternChange = {
                    if (!isSubmitted) {
                        userPattern = it
                        onDraftChanged(userPattern, userReplacement)
                    }
                },
                flags = flags,
                onFlagsChange = { if (!isSubmitted) flags = it },
                isValid = submittedResult?.isValidPattern ?: true,
                errorMessage = submittedResult?.errorMessage
            )

            if (!isSubmitted) {
                QuickSymbolBar(onInsert = { sym ->
                    userPattern += sym
                    onDraftChanged(userPattern, userReplacement)
                })
            }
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
                                text = "Idatzi ordezkapena...",
                                color = c.textSecondary.copy(alpha = 0.6f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = userReplacement,
                            onValueChange = {
                                if (!isSubmitted) {
                                    userReplacement = it
                                    onDraftChanged(userPattern, userReplacement)
                                }
                            },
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

        if (exercise.baiCases.isNotEmpty() || exercise.ezCases.isNotEmpty()) {
            val baiList = submittedResult?.baiResults?.takeIf { it.isNotEmpty() }
                ?: exercise.baiCases.map { CaseResult(it, true, false, false, emptyList()) }
            val ezList = submittedResult?.ezResults?.takeIf { it.isNotEmpty() }
                ?: exercise.ezCases.map { CaseResult(it, false, false, true, emptyList()) }

            ExamCasesCard("✓ Bai, bat etorri behar du", c.matchGreen, baiList, isSubmitted, true)
            ExamCasesCard("✗ Ez, baztertu behar du", c.errorRed, ezList, isSubmitted, false)
        }

        if (exercise.testText != null && exercise.type != ExerciseType.BAI_EZ) {
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("PROBA-TESTUA", color = c.accentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    HighlightedText(
                        text = exercise.testText,
                        matches = submittedResult?.evalResult?.matches ?: emptyList()
                    )
                    if (isSubmitted && exercise.type == ExerciseType.ORDEZKATU) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Zure emaitza: ${submittedResult?.evalResult?.replacedText ?: ""}",
                            color = if (submittedResult?.allPassed == true) c.matchGreen else c.errorRed,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (!isSubmitted) {
            if (exercise.type == ExerciseType.BAI_EZ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val passed = exercise.expectedBoolAnswer == true
                            submittedResult = ExerciseCheckResult(isValidPattern = true, allPassed = passed)
                            onAnswerSubmitted("BAI", passed)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = c.matchGreen, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✓ BAI, bat dator", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val passed = exercise.expectedBoolAnswer == false
                            submittedResult = ExerciseCheckResult(isValidPattern = true, allPassed = passed)
                            onAnswerSubmitted("EZ", passed)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = c.errorRed, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✗ EZ, ez dator", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val failRes = ExerciseCheckResult(
                                isValidPattern = true,
                                allPassed = false,
                                statusMessage = "Saltatuta — huts egindakoetan gorde da."
                            )
                            submittedResult = failRes
                            onAnswerSubmitted(userPattern, false)
                        },
                        border = BorderStroke(1.dp, c.border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.textSecondary),
                        modifier = Modifier.weight(0.4f)
                    ) {
                        Text("Saltatu", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            val res = RegexEngine.checkExercise(exercise, userPattern, userReplacement, flags)
                            submittedResult = res
                            onAnswerSubmitted(userPattern, res.allPassed)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accentBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(0.6f)
                    ) {
                        Text("Egiaztatu erantzuna", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        } else {
            val res = submittedResult!!
            Surface(
                color = if (res.allPassed) c.matchGreenBg else c.errorRedBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, if (res.allPassed) c.matchGreen else c.errorRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (res.allPassed) "ZUZENA! (+1 puntu)" else "OKERRA (huts egindakoetan gordeta)",
                        color = if (res.allPassed) c.matchGreen else c.errorRed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Ebazpen ofiziala:", color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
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
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${exercise.theoryRule}: ${exercise.theoryExplanation}",
                        color = c.textPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.accentBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (questionNumber < totalQuestions) "Hurrengo galdera" else "Ikusi emaitzak",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ExamCasesCard(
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
            Text(title, color = titleColor, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            Spacer(Modifier.height(6.dp))
            cases.forEachIndexed { idx, item ->
                if (idx > 0) HorizontalDivider(color = c.border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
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
                        ranges = if (showStatus) item.matchRanges else emptyList(),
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

@Composable
private fun ExamResultView(
    examTitle: String,
    answers: List<ExamAnswerRecord>,
    stats: ExamStats,
    onRetryFailedInThisExam: () -> Unit,
    onRetryAllFailed: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val c = LocalAppColors.current
    val total = answers.size.coerceAtLeast(1)
    val correct = answers.count { it.passed }
    val failedCount = total - correct
    val scoreTen = (correct * 10f) / total
    val percent = (correct * 100) / total

    val verdict = when {
        scoreTen >= 9.0f -> "Bikain! Azterketarako guztiz prest zaude!"
        scoreTen >= 7.0f -> "Oso ondo! Ia prest zaude, errepasatu huts txikiak."
        scoreTen >= 5.0f -> "Gaindituta! Errepikatu huts egindakoak nota igotzeko."
        else -> "Entrenatu gehiago — errepikatu huts egindakoak!"
    }
    val scoreColor = when {
        scoreTen >= 7.0f -> c.matchGreen
        scoreTen >= 5.0f -> c.warnAmber
        else -> c.errorRed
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
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = examTitle.uppercase(),
                    color = c.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = String.format(Locale.US, "%.1f / 10", scoreTen),
                    color = scoreColor,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "$correct / $total zuzen ($percent%)",
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = verdict,
                    color = scoreColor,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (failedCount > 0) {
            Button(
                onClick = onRetryFailedInThisExam,
                colors = ButtonDefaults.buttonColors(containerColor = c.errorRed, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Errepikatu huts egindakoak ($failedCount)", fontWeight = FontWeight.Bold)
            }
        } else if (stats.failedIds.isNotEmpty()) {
            Button(
                onClick = onRetryAllFailed,
                colors = ButtonDefaults.buttonColors(containerColor = c.warnAmber, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Errepikatu aurreko huts egindakoak (${stats.failedIds.size})", fontWeight = FontWeight.Bold)
            }
        }

        OutlinedButton(
            onClick = onBackToMenu,
            border = BorderStroke(1.dp, c.accentBlue),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Itzuli Azterketa menura", fontWeight = FontWeight.SemiBold)
        }

        Text(
            text = "GALDERAZ GALDERAKO LABURPENA",
            color = c.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        answers.forEach { rec ->
            Surface(
                color = c.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (rec.passed) c.matchGreen.copy(alpha = 0.45f) else c.errorRed.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${rec.exercise.displayNumber}. ${rec.exercise.prompt.replace("`", "")}",
                            color = c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = if (rec.passed) Icons.Default.CheckCircle else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (rec.passed) c.matchGreen else c.errorRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!rec.passed) {
                        Spacer(Modifier.height(6.dp))
                        Text("Ebazpena:", color = c.textSecondary, fontSize = 11.5.sp)
                        Spacer(Modifier.height(3.dp))
                        RegexCodePill(regex = rec.exercise.solutionRegex)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
