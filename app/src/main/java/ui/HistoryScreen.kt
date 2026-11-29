package com.odisha.bloodrisk.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odisha.bloodrisk.data.SavedReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    reports: List<SavedReport>,
    onOpen: (SavedReport) -> Unit,
    onClear: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onAbout: () -> Unit,
) {
    var tab by remember { mutableStateOf(0) }
    var confirm by remember { mutableStateOf(false) }

    PinkBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
            bottomBar = { AppBottomBar("history", onHome, onHistory, onAbout) },
        ) { pad ->
            Column(Modifier.padding(pad)) {
                ScreenHeader(
                    title = "My Reports",
                    onBack = onHome,
                    leadingIcon = Icons.Default.Menu,
                    trailing = {
                        IconButton(onClick = { if (reports.isNotEmpty()) confirm = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete all", tint = Maroon)
                        }
                    },
                )
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TabPill("Previous Reports", tab == 0, Modifier.weight(1f)) { tab = 0 }
                    TabPill("Statistics", tab == 1, Modifier.weight(1f)) { tab = 1 }
                }

                if (tab == 0) {
                    if (reports.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "No saved reports yet.\nGenerate a report and tap \"Save Report\".",
                                textAlign = TextAlign.Center, color = TextDark, fontSize = 15.sp,
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(reports, key = { it.id }) { item -> ReportRow(item) { onOpen(item) } }
                        }
                    }
                } else {
                    Column(Modifier.padding(16.dp)) { StatsCard(reports) }
                }
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete all reports?") },
            text = { Text("This removes every saved report from this phone. It cannot be undone.") },
            confirmButton = { TextButton(onClick = { confirm = false; onClear() }) { Text("Delete", color = RedHigh) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = if (selected) Maroon else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFE3C7CE)),
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else Maroon,
            )
        }
    }
}

@Composable
private fun ReportRow(item: SavedReport, onClick: () -> Unit) {
    val level = overallLevel(item.report)
    val whenText = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).format(Date(item.savedAt))
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).background(PinkCard, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.DateRange, contentDescription = null, tint = Maroon) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(whenText, fontSize = 14.sp, color = TextDark)
                RiskChip(level)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextDark)
        }
    }
}

@Composable
private fun StatsCard(reports: List<SavedReport>) {
    val total = reports.size
    SectionCard {
        Text("Total reports: $total", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(12.dp))
        listOf("Low", "Moderate", "High").forEach { lvl ->
            val n = reports.count { overallLevel(it.report) == lvl }
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("$lvl Risk", Modifier.width(110.dp), fontSize = 14.sp, color = TextDark)
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else n / total.toFloat() },
                    color = levelColor(lvl),
                    trackColor = levelBg(lvl),
                    modifier = Modifier.weight(1f).height(10.dp),
                )
                Text("$n", Modifier.width(32.dp), textAlign = TextAlign.End, fontSize = 14.sp, color = TextDark)
            }
        }
    }
}