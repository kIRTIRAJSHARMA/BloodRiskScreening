package com.odisha.bloodrisk.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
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
fun HealthScreen(
    form: FormState,
    loading: Boolean,
    error: String?,
    onChange: (FormState) -> Unit,
    onBack: () -> Unit,
    onSubmit: () -> Unit,
) {
    PinkBackground {
        Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
            ScreenHeader(
                title = "Health & Family Details",
                onBack = onBack,
                subtitle = "Please provide the following information",
            )
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).background(PinkCard, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Default.Person, contentDescription = null, tint = Maroon) }
                        Spacer(Modifier.width(10.dp))
                        Text("Family & Medical History", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Spacer(Modifier.height(6.dp))
                    CheckLine("Family belongs to a Scheduled Tribe / marries within the community", form.tribalGroup) {
                        onChange(form.copy(tribalGroup = it))
                    }
                    CheckLine("Parents are related by blood", form.consanguineous) {
                        onChange(form.copy(consanguineous = it))
                    }
                    CheckLine("Family history of sickle cell / thalassemia / G6PD", form.familyHistory) {
                        onChange(form.copy(familyHistory = it))
                    }
                    CheckLine("History of anaemia", form.anaemia) { onChange(form.copy(anaemia = it)) }
                    CheckLine("Past blood transfusions", form.transfusion) { onChange(form.copy(transfusion = it)) }
                    CheckLine("Severe bone/joint pain crises", form.bonePain) { onChange(form.copy(bonePain = it)) }
                    CheckLine("Dark urine/jaundice after drugs or fava beans", form.hemolysis) {
                        onChange(form.copy(hemolysis = it))
                    }
                }

                LabeledField("Number of Jaundice Episodes", form.jaundice, form.errors["jaundice"]) {
                    onChange(form.copy(jaundice = it))
                }
                LabeledField("Past Malaria Episodes", form.malaria, form.errors["malaria"]) {
                    onChange(form.copy(malaria = it))
                }

                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BloodDropLogo(logoSize = 22.dp, dna = false)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Optional Blood Test Values", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Text("(from a CBC report)", fontSize = 13.sp, color = TextDark)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    InlineField("Haemoglobin (g/dL)", form.hb, "0", form.errors["hb"], KeyboardType.Decimal) {
                        onChange(form.copy(hb = it))
                    }
                    Spacer(Modifier.height(8.dp))
                    InlineField("MCV (fL)", form.mcv, "0", form.errors["mcv"], KeyboardType.Decimal) {
                        onChange(form.copy(mcv = it))
                    }
                    Spacer(Modifier.height(8.dp))
                    InlineField("Reference ID (optional)", form.referenceId, "Enter report ID", null, KeyboardType.Text) {
                        onChange(form.copy(referenceId = it.take(40)))
                    }
                }

                if (error != null) Text(error, color = RedHigh, fontSize = 14.sp)

                PrimaryButton(
                    text = "Get Prediction", onClick = onSubmit, loading = loading,
                    trailing = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) },
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CheckLine(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked, onCheckedChange = onChecked,
            colors = CheckboxDefaults.colors(checkedColor = Maroon, uncheckedColor = Maroon),
        )
        Text(label, fontSize = 14.sp, color = TextDark, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun InlineField(
    label: String,
    value: String,
    placeholder: String,
    error: String?,
    keyboardType: KeyboardType,
    onValue: (String) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .weight(0.5f)
                .background(Color(0xFFF6EEF0), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) { Text(label, fontSize = 13.sp, color = TextDark) }
        Spacer(Modifier.width(8.dp))
        AppTextField(
            value = value, onValueChange = onValue, placeholder = placeholder,
            modifier = Modifier.weight(0.5f), error = error, keyboardType = keyboardType,
        )
    }
}