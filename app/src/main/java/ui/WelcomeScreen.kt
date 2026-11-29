package com.odisha.bloodrisk.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    PinkBackground {
        // pink wave at the bottom
        Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(320.dp)) {
            val w = size.width
            val h = size.height
            val wave = Path().apply {
                moveTo(0f, h * 0.30f)
                cubicTo(w * 0.25f, h * 0.05f, w * 0.55f, h * 0.55f, w, h * 0.22f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wave, Brush.verticalGradient(listOf(Color(0xFFF8BBD0), Color(0xFFE57373))), alpha = 0.75f)
        }

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(36.dp))
            BloodDropLogo(logoSize = 130.dp)
            Spacer(Modifier.height(16.dp))
            BrandTitle(fontSize = 38.sp)
            Spacer(Modifier.height(6.dp))
            Text("Predict. Prevent. Protect.", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
            Spacer(Modifier.height(14.dp))
            Text(
                "Assess the risk of inherited blood disorders like Sickle Cell Anemia, Thalassemia and G6PD Deficiency.",
                fontSize = 15.sp, textAlign = TextAlign.Center, color = TextDark,
            )
            Spacer(Modifier.weight(1f))
            BloodDropLogo(logoSize = 72.dp, dna = false)
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Get Started",
                onClick = onStart,
                trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) },
            )
            Spacer(Modifier.height(10.dp))
            Text("Better Screening. Healthier Tomorrow.", fontSize = 12.sp, color = TextDark)
        }
    }
}