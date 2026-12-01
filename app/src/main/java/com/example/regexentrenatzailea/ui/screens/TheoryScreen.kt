package com.example.regexentrenatzailea.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.regexentrenatzailea.data.TheoryRepository
import com.example.regexentrenatzailea.model.TheoryTopic
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.ui.components.RegexColorLegend
import com.example.regexentrenatzailea.ui.components.highlightRegex

private enum class TheoryGroup(val label: String) {
    ALL("Guztiak"),
    BASICS("Oinarria (0–5)"),
    STRUCTURE("Egitura (6–9)"),
    ADVANCED("Aurreratua (10–12)"),
    RECIPES("Errezetak ★")
}

@Composable
fun TheoryScreen(
    onTryInPlayground: (pattern: String, text: String, flags: String) -> Unit
) {
    val c = LocalAppColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf(TheoryGroup.ALL) }
    // All topics start cleanly collapsed so the full index is visible at a glance
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }

    val filtered = remember(searchQuery, selectedGroup) {
        val byGroup = when (selectedGroup) {
            TheoryGroup.ALL -> TheoryRepository.topics
            TheoryGroup.BASICS -> TheoryRepository.topics.filter {
                it.id in setOf("sarrera", "araua_1_2", "araua_3_4", "araua_5")
            }
            TheoryGroup.STRUCTURE -> TheoryRepository.topics.filter {
                it.id in setOf("araua_6", "araua_7", "araua_8", "araua_9")
            }
            TheoryGroup.ADVANCED -> TheoryRepository.topics.filter {
                it.id in setOf("araua_10", "araua_11", "araua_12")
            }
            TheoryGroup.RECIPES -> TheoryRepository.topics.filter { it.id == "errezetak" }
        }
        if (searchQuery.isBlank()) byGroup
        else {
            val q = searchQuery.trim().lowercase()
            byGroup.filter { t ->
                t.title.lowercase().contains(q) ||
                    t.summary.lowercase().contains(q) ||
                    t.rows.any {
                        it.symbol.lowercase().contains(q) ||
                            it.meaning.lowercase().contains(q) ||
                            it.example.lowercase().contains(q)
                    }
            }
        }
    }

    val anyExpanded = filtered.any { expandedMap[it.id] == true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
        // Compact single-line search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Bilatu araua edo ikurra...",
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.textSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Garbitu", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = c.accentBlue,
                unfocusedBorderColor = c.border,
                focusedContainerColor = c.surface,
                unfocusedContainerColor = c.surface,
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 6.dp)
        )

        // Category filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TheoryGroup.entries.forEach { grp ->
                val active = selectedGroup == grp
                Surface(
                    color = if (active) c.accentBlue.copy(alpha = 0.16f) else c.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (active) c.accentBlue else c.border),
                    modifier = Modifier.clickable { selectedGroup = grp }
                ) {
                    Text(
                        text = grp.label,
                        color = if (active) c.accentBlue else c.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Color legend + Expand/Collapse all control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RegexColorLegend(modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (anyExpanded) "Tolestu" else "Zabaldu",
                color = c.accentBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        val target = !anyExpanded
                        filtered.forEach { expandedMap[it.id] = target }
                    }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { topic ->
                val isExpanded = expandedMap[topic.id] == true || searchQuery.isNotBlank()
                TheoryTopicCard(
                    topic = topic,
                    expanded = isExpanded,
                    onToggle = { expandedMap[topic.id] = !isExpanded },
                    onTryInPlayground = onTryInPlayground
                )
            }
        }
    }
}

@Composable
private fun TheoryTopicCard(
    topic: TheoryTopic,
    expanded: Boolean,
    onToggle: () -> Unit,
    onTryInPlayground: (String, String, String) -> Unit
) {
    val c = LocalAppColors.current
    val previewSymbols = remember(topic.id) {
        topic.rows.take(4).joinToString("  ") { it.symbol.trim() }
    }

    Surface(
        color = c.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (expanded) c.accentBlue.copy(alpha = 0.55f) else c.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.accentBlue.copy(alpha = 0.14f))
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = topic.number,
                        color = c.accentBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        color = c.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        lineHeight = 19.sp
                    )
                    if (!expanded && previewSymbols.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = highlightRegex(previewSymbols, c),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = c.textSecondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 14.dp)
                ) {
                    HorizontalDivider(color = c.border)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = topic.summary,
                        color = c.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )

                    if (topic.rows.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.bg)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            topic.rows.forEachIndexed { idx, row ->
                                if (idx > 0) HorizontalDivider(color = c.border.copy(alpha = 0.6f))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            color = c.surface,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, c.border)
                                        ) {
                                            Text(
                                                text = highlightRegex(row.symbol.trim(), c),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.5.sp,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = row.meaning,
                                            color = c.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = highlightRegex(row.example, c),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp
                                    )
                                    if (row.note.isNotBlank()) {
                                        Text(
                                            text = row.note,
                                            color = c.textSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!topic.tip.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = c.warnAmber.copy(alpha = if (c.isDark) 0.12f else 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.warnAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = topic.tip,
                                color = c.warnAmber,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (topic.playgroundPattern != null && topic.playgroundText != null) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                onTryInPlayground(
                                    topic.playgroundPattern,
                                    topic.playgroundText,
                                    topic.playgroundFlags
                                )
                            },
                            border = BorderStroke(1.dp, c.accentBlue),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Probatu adibidea Regex101-en", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
