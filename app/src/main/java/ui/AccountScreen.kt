package com.odisha.bloodrisk.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AccountScreen(
    form: FormState,
    onChange: (FormState) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onLogin: () -> Unit,
) {
    PinkBackground {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(84.dp).background(PinkCard, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Maroon, modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Create Your Account", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(Modifier.height(4.dp))
                Text("Let's get started with your details", fontSize = 14.sp, color = TextDark)
            }
            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    value = form.name, onValueChange = { onChange(form.copy(name = it)) },
                    placeholder = "Full Name", icon = Icons.Default.Person, error = form.errors["name"],
                )
                AppTextField(
                    value = form.mobile,
                    onValueChange = { onChange(form.copy(mobile = it.filter { c -> c.isDigit() }.take(10))) },
                    placeholder = "Mobile Number", icon = Icons.Default.Phone,
                    error = form.errors["mobile"], keyboardType = KeyboardType.Phone,
                )
                DistrictField(
                    value = form.district, error = form.errors["district"],
                    onSelect = { onChange(form.copy(district = it)) },
                )
                AppTextField(
                    value = form.age, onValueChange = { onChange(form.copy(age = it)) },
                    placeholder = "Age (Years)", icon = Icons.Default.DateRange,
                    error = form.errors["age"], keyboardType = KeyboardType.Decimal,
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Sex", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SexButton("♂  Male", form.sexMale, Modifier.weight(1f)) { onChange(form.copy(sexMale = true)) }
                SexButton("♀  Female", !form.sexMale, Modifier.weight(1f)) { onChange(form.copy(sexMale = false)) }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().clickable { onChange(form.copy(consent = !form.consent)) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = form.consent,
                    onCheckedChange = { onChange(form.copy(consent = it)) },
                    colors = CheckboxDefaults.colors(checkedColor = Maroon, uncheckedColor = Maroon),
                )
                Text(
                    "I agree that my health answers are sent to the screening server to generate a risk estimate. " +
                            "My name and mobile number stay on this phone.",
                    fontSize = 12.sp, color = TextDark, modifier = Modifier.weight(1f),
                )
            }
            form.errors["consent"]?.let { Text(it, color = RedHigh, fontSize = 12.sp) }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = "Continue", onClick = onContinue,
                trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) },
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already have an account?  ", fontSize = 14.sp, color = TextDark)
                Text(
                    "Login", fontSize = 14.sp, color = Crimson, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onLogin),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SexButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Maroon else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFE3C7CE)),
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            Text(
                label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else TextDark,
            )
        }
    }
}