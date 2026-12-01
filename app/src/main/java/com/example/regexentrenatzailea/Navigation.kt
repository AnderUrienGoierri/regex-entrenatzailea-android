package com.example.regexentrenatzailea

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regexentrenatzailea.data.ExerciseRepository
import com.example.regexentrenatzailea.data.ProgressStore
import com.example.regexentrenatzailea.engine.RegexFlags
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.ui.screens.ExamScreen
import com.example.regexentrenatzailea.ui.screens.ExerciseDetailScreen
import com.example.regexentrenatzailea.ui.screens.ExercisesScreen
import com.example.regexentrenatzailea.ui.screens.PlaygroundScreen
import com.example.regexentrenatzailea.ui.screens.TheoryScreen

private enum class BottomTab(val label: String) {
    TEORIA("Teoria"),
    ARIKETAK("Ariketak"),
    AZTERKETA("Azterketa"),
    REGEX101("Regex101")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(
    progressStore: ProgressStore,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val c = LocalAppColors.current

    // Restore last tab, active exercise, and playground state from persistent storage
    val initialTab = remember {
        val saved = progressStore.getLastTab()
        BottomTab.entries.find { it.name == saved } ?: BottomTab.ARIKETAK
    }
    val initialPg = remember { progressStore.getPlayground() }

    var currentTab by remember { mutableStateOf(initialTab) }
    var activeExerciseId by remember { mutableStateOf(progressStore.getActiveExerciseId()) }
    var completedIds by remember { mutableStateOf(progressStore.getCompletedIds()) }

    var pgPattern by remember { mutableStateOf(initialPg.pattern) }
    var pgText by remember { mutableStateOf(initialPg.text) }
    var pgFlags by remember { mutableStateOf(initialPg.flags) }

    LaunchedEffect(currentTab) { progressStore.saveLastTab(currentTab.name) }
    LaunchedEffect(activeExerciseId) { progressStore.saveActiveExerciseId(activeExerciseId) }
    LaunchedEffect(pgPattern, pgText, pgFlags) { progressStore.savePlayground(pgPattern, pgText, pgFlags) }

    val openInPlayground: (String, String, String) -> Unit = { pat, txt, fl ->
        pgPattern = pat
        pgText = txt
        pgFlags = RegexFlags(
            global = 'g' in fl,
            multiline = 'm' in fl,
            ignoreCase = 'i' in fl
        )
        activeExerciseId = null
        currentTab = BottomTab.REGEX101
    }

    val activeExercise = activeExerciseId?.let { ExerciseRepository.getById(it) }
    val totalExercisesCount = ExerciseRepository.allExercises.size

    Scaffold(
        containerColor = c.bg,
        topBar = {
            TopAppBar(
                title = {
                    if (activeExercise != null) {
                        Text(
                            text = "Ariketa ${activeExercise.displayNumber} / $totalExercisesCount",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    } else {
                        val subtitle = when (currentTab) {
                            BottomTab.TEORIA -> "Teoria (12 Arauak)"
                            BottomTab.ARIKETAK -> "Ariketak (${completedIds.size}/$totalExercisesCount)"
                            BottomTab.AZTERKETA -> "Azterketa"
                            BottomTab.REGEX101 -> "Regex101"
                        }
                        Text(
                            text = "RegEx · $subtitle",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 17.sp
                        )
                    }
                },
                navigationIcon = {
                    if (activeExercise != null) {
                        IconButton(onClick = { activeExerciseId = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atzera",
                                tint = c.topBarText
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clickable(onClick = onToggleTheme)
                    ) {
                        Text(
                            text = if (isDarkTheme) "☀ Argia" else "☾ Iluna",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.topBar,
                    titleContentColor = c.topBarText
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = c.surface) {
                NavigationBarItem(
                    selected = currentTab == BottomTab.TEORIA && activeExercise == null,
                    onClick = {
                        activeExerciseId = null
                        currentTab = BottomTab.TEORIA
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    label = { Text("Teoria", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accentBlue,
                        selectedTextColor = c.accentBlue,
                        unselectedIconColor = c.textSecondary,
                        unselectedTextColor = c.textSecondary,
                        indicatorColor = c.accentBlue.copy(alpha = 0.14f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == BottomTab.ARIKETAK || activeExercise != null,
                    onClick = {
                        activeExerciseId = null
                        currentTab = BottomTab.ARIKETAK
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Ariketak", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accentBlue,
                        selectedTextColor = c.accentBlue,
                        unselectedIconColor = c.textSecondary,
                        unselectedTextColor = c.textSecondary,
                        indicatorColor = c.accentBlue.copy(alpha = 0.14f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == BottomTab.AZTERKETA && activeExercise == null,
                    onClick = {
                        activeExerciseId = null
                        currentTab = BottomTab.AZTERKETA
                    },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("Azterketa", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accentBlue,
                        selectedTextColor = c.accentBlue,
                        unselectedIconColor = c.textSecondary,
                        unselectedTextColor = c.textSecondary,
                        indicatorColor = c.accentBlue.copy(alpha = 0.14f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == BottomTab.REGEX101 && activeExercise == null,
                    onClick = {
                        activeExerciseId = null
                        currentTab = BottomTab.REGEX101
                    },
                    icon = { Icon(Icons.Default.Build, contentDescription = null) },
                    label = { Text("Regex101", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accentBlue,
                        selectedTextColor = c.accentBlue,
                        unselectedIconColor = c.textSecondary,
                        unselectedTextColor = c.textSecondary,
                        indicatorColor = c.accentBlue.copy(alpha = 0.14f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (activeExercise != null) {
                ExerciseDetailScreen(
                    exercise = activeExercise,
                    isCompleted = activeExercise.id in completedIds,
                    progressStore = progressStore,
                    onMarkCompleted = { id, done ->
                        completedIds = progressStore.markCompleted(id, done)
                    },
                    onNavigateExercise = { nextId -> activeExerciseId = nextId },
                    onOpenInPlayground = openInPlayground
                )
            } else {
                when (currentTab) {
                    BottomTab.TEORIA -> TheoryScreen(onTryInPlayground = openInPlayground)
                    BottomTab.ARIKETAK -> ExercisesScreen(
                        completedIds = completedIds,
                        onOpenExercise = { id -> activeExerciseId = id }
                    )
                    BottomTab.AZTERKETA -> ExamScreen(progressStore = progressStore)
                    BottomTab.REGEX101 -> PlaygroundScreen(
                        pattern = pgPattern,
                        onPatternChange = { pgPattern = it },
                        testText = pgText,
                        onTestTextChange = { pgText = it },
                        flags = pgFlags,
                        onFlagsChange = { pgFlags = it }
                    )
                }
            }
        }
    }
}
