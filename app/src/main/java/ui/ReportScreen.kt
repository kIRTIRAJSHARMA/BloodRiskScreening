package com.odisha.bloodrisk.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.odisha.bloodrisk.data.ConditionResult
import com.odisha.bloodrisk.data.PredictResponse



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(r: PredictResponse, onBack: () -> Unit) {
    val ctx = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Risk report") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { shareReport(ctx, r) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.padding(pad).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (r.demoMode) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))) {
                        Text(
                            "Demo mode: model trained on simulated data. Not for real health decisions.",
                            modifier = Modifier.padding(12.dp),
                            color = Color.Black,
                        )
                    }
                }
            }
            item {
                val ref = r.referenceId?.let { "  |  Ref $it" } ?: ""
                Text("${r.date}  |  ${r.district}  |  Age ${r.age.toInt()}$ref", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (r.screeningRecommended) "Screening test recommended" else "No screening flag raised",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (r.screeningRecommended) levelColor("High") else levelColor("Low"),
                )
            }

            items(r.conditions) { ConditionCard(it) }

            val flagged = r.conditions.filter { it.urgentSigns.isNotEmpty() }
            if (flagged.isNotEmpty()) {
                item {
                    Card(
                        border = BorderStroke(2.dp, levelColor("High")),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA)),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            val who = if (r.isChild) "your child has" else "you have"
                            Text(
                                "Go to the nearest hospital straight away if $who:",
                                color = levelColor("High"),
                                fontWeight = FontWeight.Bold,
                            )
                            flagged.forEach { c ->
                                Spacer(Modifier.height(8.dp))
                                Text(c.name, fontWeight = FontWeight.SemiBold, color = Color.Black)
                                c.urgentSigns.forEach { Text("•  $it", color = Color.Black) }
                            }
                        }
                    }
                }
            }

            item {
                Text(r.disclaimer, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ConditionCard(c: ConditionResult) {
    val color = levelColor(c.level)
    Card(border = BorderStroke(1.dp, color.copy(alpha = 0.5f))) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(c.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "${c.level} risk  (estimated ${"%.1f".format(c.probability * 100)}%)",
                color = color,
                fontWeight = FontWeight.SemiBold,
            )
            LinearProgressIndicator(
                progress = { c.probability.toFloat() },
                color = color,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Main contributing factors", fontWeight = FontWeight.SemiBold)
            c.reasons.ifEmpty { listOf("No single dominant factor") }.forEach { Text("•  $it") }
            Text("Suggested next steps", fontWeight = FontWeight.SemiBold)
            c.nextSteps.forEach { Text("•  $it") }
        }
    }
}

private fun shareReport(ctx: Context, r: PredictResponse) {
    val text = buildString {
        appendLine("Inherited Blood Disorder Risk Report (${r.date})")
        appendLine("District: ${r.district}, Age: ${r.age.toInt()}")
        r.conditions.forEach {
            appendLine("${it.name}: ${it.level} (${"%.1f".format(it.probability * 100)}%)")
        }
        appendLine()
        append(r.disclaimer)
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    ctx.startActivity(Intent.createChooser(send, "Share report"))
}