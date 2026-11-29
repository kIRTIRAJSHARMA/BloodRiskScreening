package com.odisha.bloodrisk.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odisha.bloodrisk.data.DISTRICTS
import com.odisha.bloodrisk.data.PredictResponse
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ---------- Colours ----------
val Maroon = Color(0xFF9B1B30)
val MaroonDark = Color(0xFF7A1224)
val Crimson = Color(0xFFD32F2F)
val PinkLight = Color(0xFFFFF1F4)
val PinkMid = Color(0xFFFCE4EC)
val PinkCard = Color(0xFFF8D7DF)
val TextDark = Color(0xFF2B1B1F)
val GreenOk = Color(0xFF2E7D32)
val RedHigh = Color(0xFFC62828)

fun levelColor(level: String): Color = when (level) {
    "High" -> RedHigh
    "Moderate" -> Color(0xFFEF6C00)
    else -> GreenOk
}

fun levelBg(level: String): Color = when (level) {
    "High" -> Color(0xFFFFDDE0)
    "Moderate" -> Color(0xFFFFF0B3)
    else -> Color(0xFFDDF3DF)
}

/** One overall level for the whole report: the worst of the three conditions. */
fun overallLevel(r: PredictResponse): String = when {
    r.conditions.any { it.level == "High" } -> "High"
    r.conditions.any { it.level == "Moderate" } -> "Moderate"
    else -> "Low"
}

// ---------- Background ----------
@Composable
fun PinkBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PinkLight, PinkMid))),
        content = content,
    )
}

// ---------- Logo (blood drop with DNA, or with a plus) ----------
private fun dropPath(x: Float, y: Float, w: Float, h: Float): Path = Path().apply {
    moveTo(x + w * 0.5f, y)
    cubicTo(x + w * 0.5f, y, x + w * 0.04f, y + h * 0.48f, x + w * 0.04f, y + h * 0.68f)
    cubicTo(x + w * 0.04f, y + h * 0.88f, x + w * 0.25f, y + h, x + w * 0.5f, y + h)
    cubicTo(x + w * 0.75f, y + h, x + w * 0.96f, y + h * 0.88f, x + w * 0.96f, y + h * 0.68f)
    cubicTo(x + w * 0.96f, y + h * 0.48f, x + w * 0.5f, y, x + w * 0.5f, y)
    close()
}

@Composable
fun BloodDropLogo(logoSize: Dp, modifier: Modifier = Modifier, dna: Boolean = true) {
    Canvas(modifier.size(logoSize)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        drawPath(dropPath(0f, 0f, w, h), Brush.verticalGradient(listOf(Crimson, MaroonDark)))
        if (dna) {
            val top = h * 0.30f
            val bottom = h * 0.82f
            val amp = w * 0.13f
            val strokeW = w * 0.04f
            val p1 = Path()
            val p2 = Path()
            val steps = 40
            for (i in 0..steps) {
                val t = i / steps.toFloat()
                val y = top + (bottom - top) * t
                val s = sin(t * 2f * PI.toFloat() * 1.25f)
                if (i == 0) {
                    p1.moveTo(cx + amp * s, y); p2.moveTo(cx - amp * s, y)
                } else {
                    p1.lineTo(cx + amp * s, y); p2.lineTo(cx - amp * s, y)
                }
            }
            drawPath(p1, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            drawPath(p2, Color.White, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            for (k in 1..5) {
                val t = k / 6f
                val y = top + (bottom - top) * t
                val s = sin(t * 2f * PI.toFloat() * 1.25f)
                drawLine(Color.White, Offset(cx - amp * s, y), Offset(cx + amp * s, y), strokeWidth = strokeW * 0.6f)
            }
        } else {
            val bar = w * 0.13f
            val len = w * 0.40f
            val cy = h * 0.66f
            drawRoundRect(Color.White, Offset(cx - len / 2f, cy - bar / 2f), Size(len, bar), CornerRadius(bar / 2f))
            drawRoundRect(Color.White, Offset(cx - bar / 2f, cy - len / 2f), Size(bar, len), CornerRadius(bar / 2f))
        }
    }
}

@Composable
fun BrandTitle(fontSize: TextUnit) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = TextDark)) { append("BloodCare ") }
            withStyle(SpanStyle(color = Crimson)) { append("AI") }
        },
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
    )
}

// ---------- Risk gauge ----------
@Composable
fun RiskGauge(level: String, modifier: Modifier = Modifier) {
    val frac = when (level) {
        "High" -> 0.86f
        "Moderate" -> 0.5f
        else -> 0.14f
    }
    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        val stroke = 34.dp.toPx()
        val arcW = min(this.size.width * 0.78f, 300.dp.toPx())
        val left = (this.size.width - arcW) / 2f
        val top = stroke / 2f
        val cx = left + arcW / 2f
        val cy = top + arcW / 2f
        val brush = Brush.sweepGradient(
            0.5f to Color(0xFF2E7D32),
            0.62f to Color(0xFF9CCC65),
            0.75f to Color(0xFFFFC107),
            0.88f to Color(0xFFEF6C00),
            1.0f to Color(0xFFC62828),
            center = Offset(cx, cy),
        )
        drawArc(
            brush = brush, startAngle = 180f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(left, top), size = Size(arcW, arcW), style = Stroke(width = stroke),
        )
        // centre drop
        val dw = 40.dp.toPx()
        val dh = 52.dp.toPx()
        drawPath(dropPath(cx - dw / 2f, cy - dh - 4.dp.toPx(), dw, dh), MaroonDark)
        // level marker on the arc
        val ang = (180f + 180f * frac) * (PI.toFloat() / 180f)
        val r = arcW / 2f
        val mx = cx + r * cos(ang)
        val my = cy + r * sin(ang)
        drawCircle(Color.White, radius = stroke * 0.62f, center = Offset(mx, my))
        drawCircle(levelColor(level), radius = stroke * 0.42f, center = Offset(mx, my))
    }
}

// ---------- Buttons ----------
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Maroon, contentColor = Color.White,
            disabledContainerColor = Maroon.copy(alpha = 0.55f), disabledContentColor = Color.White,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

@Composable
fun OutlineAction(text: String, onClick: () -> Unit, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.5.dp, Maroon),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Maroon),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

// ---------- Cards, chips, header ----------
@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun RiskChip(level: String) {
    Text(
        "$level Risk",
        color = levelColor(level),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(levelBg(level), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)?,
    subtitle: String? = null,
    leadingIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().statusBarsPadding()) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .height(48.dp)
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(leadingIcon, contentDescription = "Back", tint = TextDark)
                }
            }
            Text(
                title, Modifier.align(Alignment.Center),
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDark,
            )
            if (trailing != null) {
                Box(Modifier.align(Alignment.CenterEnd)) { trailing() }
            }
        }
        if (subtitle != null) {
            Text(
                subtitle, Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center, fontSize = 13.sp, color = TextDark,
            )
        }
    }
}

// ---------- Input fields ----------
@Composable
fun fieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    disabledContainerColor = Color.White,
    focusedBorderColor = Maroon,
    unfocusedBorderColor = Color(0xFFE3C7CE),
    cursorColor = Maroon,
)

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false,
) {
    val leading: (@Composable () -> Unit)? =
        if (icon != null) { { Icon(icon, contentDescription = null, tint = Maroon) } } else null
    val support: (@Composable () -> Unit)? =
        if (error != null) { { Text(error) } } else null
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        placeholder = { Text(placeholder, color = Color(0xFF8A7378)) },
        leadingIcon = leading,
        supportingText = support,
        isError = error != null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = fieldColors(),
    )
}

@Composable
fun DistrictField(value: String, error: String?, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        AppTextField(
            value = value, onValueChange = {}, placeholder = "District",
            icon = Icons.Default.LocationOn, error = error, readOnly = true,
        )
        Box(Modifier.matchParentSize().clickable { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DISTRICTS.forEach { d ->
                DropdownMenuItem(text = { Text(d) }, onClick = { onSelect(d); open = false })
            }
        }
    }
}

@Composable
fun LabeledField(label: String, value: String, error: String?, decimal: Boolean = false, onValue: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextDark)
        Spacer(Modifier.height(4.dp))
        AppTextField(
            value = value, onValueChange = onValue, placeholder = "0", error = error,
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
        )
    }
}

// ---------- Bottom navigation ----------
@Composable
fun AppBottomBar(selected: String, onHome: () -> Unit, onHistory: () -> Unit, onAbout: () -> Unit) {
    NavigationBar(containerColor = Color.White) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Maroon, selectedTextColor = Maroon, indicatorColor = PinkCard,
            unselectedIconColor = Color.Gray, unselectedTextColor = Color.Gray,
        )
        NavigationBarItem(
            selected = selected == "home", onClick = onHome, colors = colors,
            icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Home") },
        )
        NavigationBarItem(
            selected = selected == "history", onClick = onHistory, colors = colors,
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) }, label = { Text("History") },
        )
        NavigationBarItem(
            selected = selected == "about", onClick = onAbout, colors = colors,
            icon = { Icon(Icons.Default.Info, contentDescription = null) }, label = { Text("About") },
        )
    }
}