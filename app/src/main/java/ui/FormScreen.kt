package com.odisha.bloodrisk.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.odisha.bloodrisk.data.DISTRICTS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    form: FormState,
    loading: Boolean,
    error: String?,
    onChange: (FormState) -> Unit,
    onSubmit: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Blood Disorder Screening") }) }) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Sickle cell, thalassemia and G6PD deficiency. A screening estimate, not a diagnosis.",
                style = MaterialTheme.typography.bodyMedium,
            )

            // ---- District dropdown ----
            var open by remember { mutableStateOf(false) }
            Box {
                OutlinedTextField(
                    value = form.district,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("District") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    isError = "district" in form.errors,
                    supportingText = { form.errors["district"]?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
                Box(Modifier.matchParentSize().clickable { open = true })
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    DISTRICTS.forEach { d ->
                        DropdownMenuItem(
                            text = { Text(d) },
                            onClick = { onChange(form.copy(district = d)); open = false },
                        )
                    }
                }
            }

            NumberField("Age (years)", form.age, form.errors["age"], decimal = true) {
                onChange(form.copy(age = it))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sex:  ")
                RadioButton(selected = form.sexMale, onClick = { onChange(form.copy(sexMale = true)) })
                Text("Male")
                Spacer(Modifier.width(16.dp))
                RadioButton(selected = !form.sexMale, onClick = { onChange(form.copy(sexMale = false)) })
                Text("Female")
            }

            CheckRow("Family belongs to a Scheduled Tribe / marries within the community", form.tribalGroup) {
                onChange(form.copy(tribalGroup = it))
            }
            CheckRow("Parents are related by blood", form.consanguineous) {
                onChange(form.copy(consanguineous = it))
            }
            CheckRow("Family history of sickle cell / thalassemia / G6PD", form.familyHistory) {
                onChange(form.copy(familyHistory = it))
            }
            CheckRow("History of anaemia", form.anaemia) { onChange(form.copy(anaemia = it)) }
            CheckRow("Past blood transfusions", form.transfusion) { onChange(form.copy(transfusion = it)) }
            CheckRow("Severe bone/joint pain crises", form.bonePain) { onChange(form.copy(bonePain = it)) }
            CheckRow("Dark urine/jaundice after drugs or fava beans", form.hemolysis) {
                onChange(form.copy(hemolysis = it))
            }

            NumberField("Jaundice episodes", form.jaundice, form.errors["jaundice"]) {
                onChange(form.copy(jaundice = it))
            }
            NumberField("Past malaria episodes", form.malaria, form.errors["malaria"]) {
                onChange(form.copy(malaria = it))
            }

            Text("Optional blood test values (from a CBC report)", style = MaterialTheme.typography.titleSmall)
            NumberField("Haemoglobin (g/dL)", form.hb, form.errors["hb"], decimal = true) {
                onChange(form.copy(hb = it))
            }
            NumberField("MCV (fL)", form.mcv, form.errors["mcv"], decimal = true) {
                onChange(form.copy(mcv = it))
            }

            OutlinedTextField(
                value = form.referenceId,
                onValueChange = { onChange(form.copy(referenceId = it.take(40))) },
                label = { Text("Reference ID (optional, do not enter a name)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            CheckRow(
                "I consent to my answers being sent to generate a risk estimate. They are not stored.",
                form.consent,
            ) { onChange(form.copy(consent = it)) }
            form.errors["consent"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(onClick = onSubmit, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Generate report")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChecked(!checked) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, Modifier.weight(1f))
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    error: String?,
    decimal: Boolean = false,
    onValue: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}