package com.odisha.bloodrisk.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen(onBack: () -> Unit, onHome: () -> Unit, onHistory: () -> Unit, onAbout: () -> Unit) {
    PinkBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
            bottomBar = { AppBottomBar("about", onHome, onHistory, onAbout) },
        ) { pad ->
            Column(Modifier.padding(pad)) {
                ScreenHeader(title = "About", onBack = onBack)
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(8.dp))
                    BloodDropLogo(logoSize = 120.dp, dna = false)
                    Spacer(Modifier.height(10.dp))
                    BrandTitle(fontSize = 32.sp)
                    Text("Early Detection. Healthier Future.", fontSize = 15.sp, color = TextDark)
                    Spacer(Modifier.height(16.dp))

                    Text(
                        "This app uses demographic, clinical-history and district-level data to estimate the risk of " +
                                "inherited blood disorders such as Sickle Cell Anemia, Thalassemia and G6PD Deficiency, " +
                                "especially in regions where endogamy and malaria are common.",
                        fontSize = 14.sp, color = TextDark, textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PinkCard, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    )
                    Spacer(Modifier.height(18.dp))

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Canvas(Modifier.size(40.dp)) {
                            val r = this.size.minDimension / 2f
                            drawCircle(Maroon, r)
                            drawCircle(Color.White, r * 0.72f)
                            drawCircle(Maroon, r * 0.46f)
                            drawCircle(Color.White, r * 0.2f)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Our Goal", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Text(
                                "To support early screening and preventive healthcare for at-risk individuals.",
                                fontSize = 14.sp, color = TextDark,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        "This is a screening estimate, not a diagnosis. Only laboratory tests can confirm a condition.",
                        fontSize = 12.sp, color = TextDark, textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0xFFE3C7CE))
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Developed with ", fontSize = 13.sp, color = TextDark)
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = RedHigh, modifier = Modifier.size(16.dp))
                        Text(" for a healthier community", fontSize = 13.sp, color = TextDark)
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}