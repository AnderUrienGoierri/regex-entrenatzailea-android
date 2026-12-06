package com.example.regexentrenatzailea.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regexentrenatzailea.data.ExerciseRepository
import com.example.regexentrenatzailea.model.Exercise
import com.example.regexentrenatzailea.model.ExerciseCategory
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.ui.components.ExerciseTypeBadge

private enum class ExerciseFilter(val label: String) {
    ALL("Guztiak (83)"),
    PENDING("Ebatzi gabeak"),
    CAT_SAIOA_2("2. Saioa · Masters (28)"),
    CAT_1_35("1–35 Ariketak"),
    CAT_OINARRIZKOA("Oinarrizkoa (G1–G4)"),
    CAT_ERTAINA("Ertaina (G5–G8)"),
    CAT_AURRERATUA("Aurreratua (G9–G12)"),
    CAT_ETXERAKO("Etxerakoak (E1–E8)")
}

@Composable
fun ExercisesScreen(
    completedIds: Set<String>,
    onOpenExercise: (String) -> Unit
) {
    val c = LocalAppColors.current
    var selectedFilter by remember { mutableStateOf(ExerciseFilter.ALL) }
    val all = ExerciseRepository.allExercises
    val totalCount = all.size
    val completedCount = completedIds.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    val filtered = remember(selectedFilter, completedIds) {
        when (selectedFilter) {
            ExerciseFilter.ALL -> all
            ExerciseFilter.PENDING -> all.filter { it.id !in completedIds }
            ExerciseFilter.CAT_1_35 -> all.filter { it.category == ExerciseCategory.ARIKETAK_1_35 }
            ExerciseFilter.CAT_OINARRIZKOA -> all.filter { it.category == ExerciseCategory.OINARRIZKOA }
            ExerciseFilter.CAT_ERTAINA -> all.filter { it.category == ExerciseCategory.ERTAINA }
            ExerciseFilter.CAT_AURRERATUA -> all.filter { it.category == ExerciseCategory.AURRERATUA }
            ExerciseFilter.CAT_ETXERAKO -> all.filter { it.category == ExerciseCategory.ETXERAKO }
            ExerciseFilter.CAT_SAIOA_2 -> all.filter { it.category == ExerciseCategory.SAIOA_2 }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
        Surface(
            color = c.surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Zure aurrerapena",
                        color = c.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "$completedCount / $totalCount ebatzita",
                        color = if (completedCount == totalCount) c.matchGreen else c.accentBlue,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (completedCount == totalCount) c.matchGreen else c.accentBlue,
                    trackColor = c.surfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExerciseFilter.entries.forEach { filter ->
                val active = selectedFilter == filter
                Surface(
                    color = if (active) c.accentBlue.copy(alpha = 0.16f) else c.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (active) c.accentBlue else c.border),
                    modifier = Modifier.clickable { selectedFilter = filter }
                ) {
                    Text(
                        text = filter.label,
                        color = if (active) c.accentBlue else c.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { exercise ->
                ExerciseListCard(
                    exercise = exercise,
                    isCompleted = exercise.id in completedIds,
                    onClick = { onOpenExercise(exercise.id) }
                )
            }
        }
    }
}

@Composable
private fun ExerciseListCard(
    exercise: Exercise,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val c = LocalAppColors.current
    Surface(
        color = c.surface,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(
            1.dp,
            if (isCompleted) c.matchGreen.copy(alpha = 0.5f) else c.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) c.matchGreen.copy(alpha = 0.18f) else c.surfaceElevated
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Ebatzita",
                        tint = c.matchGreen,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = exercise.displayNumber,
                        color = c.accentBlue,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${exercise.displayNumber}. ${exercise.sectionTitle}",
                        color = c.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    ExerciseTypeBadge(exercise.type)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = exercise.prompt.replace("`", ""),
                    color = c.textPrimary,
                    fontSize = 13.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = c.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
