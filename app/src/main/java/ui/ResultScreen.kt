package com.odisha.bloodrisk.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odisha.bloodrisk.data.ConditionResult
import com.odisha.bloodrisk.data.PredictResponse

private fun summaryText(level: String): String = when (level) {
    "High" -> "Your answers suggest a high risk. Please get tested soon."
    "Moderate" -> "Some of your answers suggest a moderate risk. A screening test is recommended."
    else -> "Based on the provided information, you appear to be at low risk."
}

private fun explainText(level: String): String = when (level) {
    "High" -> "This means there is a high chance of sickle cell anemia, thalassemia or G6PD deficiency. " +
            "Only a blood test can confirm it, so please consult a doctor soon."
    "Moderate" -> "This means there is a noticeable chance of sickle cell anemia, thalassemia or G6PD deficiency. " +
            "Please see a healthcare professional for confirmatory blood tests."
    else -> "This means the chances of you having sickle cell anemia, thalassemia or G6PD deficiency are low. " +
            "However, for confirmation and better care, consult a healthcare professional."
}

@Composable
fun ResultScreen(
    r: PredictResponse,
    saved: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onTestAgain: () -> Unit,
) {
    val level = overallLevel(r)
    val color = levelColor(level)

    PinkBackground {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ScreenHeader(title = "Your Result", onBack = onBack)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (r.demoMode) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    ) {
                        Text(
                            "Demo mode: model trained on simulated data. Not for real health decisions.",
                            modifier = Modifier.padding(12.dp), color = Color.Black, fontSize = 13.sp,
                        )
                    }
                }

                RiskGauge(level)
                Text("$level Risk", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = color)
                Text("of Inherited Blood Disorders", fontSize = 17.sp, color = TextDark)

                Row(
                    Modifier.fillMaxWidth().background(levelBg(level), RoundedCornerShape(14.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (level == "Low") Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null, tint = color,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(summaryText(level), fontSize = 14.sp, color = TextDark)
                }

                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Maroon)
                        Spacer(Modifier.width(8.dp))
                        Text("About This Result", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(explainText(level), fontSize = 14.sp, color = TextDark)
                }

                Text(
                    "Detailed results", Modifier.fillMaxWidth(),
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark,
                )
                r.conditions.forEach { ConditionCard(it) }

                val flagged = r.conditions.filter { it.urgentSigns.isNotEmpty() }
                if (flagged.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(2.dp, RedHigh),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDECEA)),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            val who = if (r.isChild) "your child has" else "you have"
                            Text(
                                "Go to the nearest hospital straight away if $who:",
                                color = RedHigh, fontWeight = FontWeight.Bold,
                            )
                            flagged.forEach { c ->
                                Spacer(Modifier.height(8.dp))
                                Text(c.name, fontWeight = FontWeight.SemiBold, color = Color.Black)
                                c.urgentSigns.forEach { Text("•  $it", color = Color.Black, fontSize = 14.sp) }
                            }
                        }
                    }
                }

                Text(r.disclaimer, fontSize = 12.sp, color = TextDark)

                PrimaryButton(
                    text = if (saved) "Saved" else "Save Report",
                    onClick = onSave,
                    enabled = !saved,
                )
                OutlineAction(text = "Test Again", onClick = onTestAgain, icon = Icons.Default.Refresh)
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ConditionCard(c: ConditionResult) {
    val color = levelColor(c.level)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(
                "${c.level} risk  (estimated ${"%.1f".format(c.probability * 100)}%)",
                color = color, fontWeight = FontWeight.SemiBold,
            )
            LinearProgressIndicator(
                progress = { c.probability.toFloat().coerceIn(0f, 1f) },
                color = color,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Main contributing factors", fontWeight = FontWeight.SemiBold, color = TextDark)
            c.reasons.ifEmpty { listOf("No single dominant factor") }
                .forEach { Text("•  $it", fontSize = 14.sp, color = TextDark) }
            Text("Suggested next steps", fontWeight = FontWeight.SemiBold, color = TextDark)
            c.nextSteps.forEach { Text("•  $it", fontSize = 14.sp, color = TextDark) }
        }
    }
}