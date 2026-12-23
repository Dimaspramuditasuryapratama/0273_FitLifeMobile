package com.example.fitlifemobile.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitlifemobile.domain.ActivityLevel
import com.example.fitlifemobile.domain.Gender
import com.example.fitlifemobile.domain.Goal

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var gender by remember { mutableStateOf(Gender.PRIA) }
    var ageText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf(ActivityLevel.SEDANG) }
    var goal by remember { mutableStateOf(Goal.JAGA) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Kalkulator IMT & Kalori",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Gender.entries.forEach { item ->
                FilterChip(
                    selected = gender == item,
                    onClick = { gender = item },
                    label = { Text(item.label) }
                )
            }
        }

        OutlinedTextField(
            value = ageText,
            onValueChange = { ageText = it; viewModel.clearErrors() },
            label = { Text("Usia (tahun)") },
            singleLine = true,
            isError = uiState.ageError != null,
            supportingText = uiState.ageError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = heightText,
            onValueChange = { heightText = it; viewModel.clearErrors() },
            label = { Text("Tinggi Badan (cm)") },
            singleLine = true,
            isError = uiState.heightError != null,
            supportingText = uiState.heightError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = weightText,
            onValueChange = { weightText = it; viewModel.clearErrors() },
            label = { Text("Berat Badan (kg)") },
            singleLine = true,
            isError = uiState.weightError != null,
            supportingText = uiState.weightError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Aktivitas", style = MaterialTheme.typography.labelLarge)
        ActivityLevel.entries.forEach { level ->
            FilterChip(
                selected = activity == level,
                onClick = { activity = level },
                label = { Text(level.label) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text("Tujuan", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Goal.entries.forEach { item ->
                FilterChip(
                    selected = goal == item,
                    onClick = { goal = item },
                    label = { Text(item.label) }
                )
            }
        }

        Button(
            onClick = {
                viewModel.calculate(gender, ageText, heightText, weightText, activity, goal)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Hitung Sekarang")
        }

        uiState.summary?.let { summary ->
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Hasil Perhitungan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "IMT: ${summary.bmiResult.bmi} (${summary.bmiResult.category})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider()
                    Text("BMR (Kalori Istirahat): ${summary.calorieResult.bmr} kkal/hari")
                    Text("TDEE (${summary.activityLabel}): ${summary.calorieResult.tdee} kkal/hari")
                    Text(
                        text = "Target Kalori (${summary.goalLabel}): ${summary.calorieResult.targetCalories} kkal/hari",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}