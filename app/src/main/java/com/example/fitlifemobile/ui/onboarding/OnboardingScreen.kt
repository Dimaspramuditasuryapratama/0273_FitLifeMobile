package com.example.fitlifemobile.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
fun OnboardingScreen(
    viewModel: ProfileViewModel,
    onProfileSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var selectedGender by remember { mutableStateOf(Gender.PRIA) }
    var ageText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var selectedActivity by remember { mutableStateOf(ActivityLevel.SEDANG) }
    var selectedGoal by remember { mutableStateOf(Goal.JAGA) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.resetSaved()
            onProfileSaved()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Lengkapi Data Fisik",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Data ini digunakan untuk menghitung IMT, BMR, dan target kalori harianmu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text("Jenis Kelamin", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Gender.entries.forEach { gender ->
                FilterChip(
                    selected = selectedGender == gender,
                    onClick = { selectedGender = gender },
                    label = { Text(gender.label) }
                )
            }
        }

        OutlinedTextField(
            value = ageText,
            onValueChange = {
                ageText = it
                viewModel.clearErrors()
            },
            label = { Text("Usia (tahun)") },
            singleLine = true,
            isError = uiState.ageError != null,
            supportingText = uiState.ageError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = heightText,
            onValueChange = {
                heightText = it
                viewModel.clearErrors()
            },
            label = { Text("Tinggi Badan (cm)") },
            singleLine = true,
            isError = uiState.heightError != null,
            supportingText = uiState.heightError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = weightText,
            onValueChange = {
                weightText = it
                viewModel.clearErrors()
            },
            label = { Text("Berat Badan (kg)") },
            singleLine = true,
            isError = uiState.weightError != null,
            supportingText = uiState.weightError?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Tingkat Aktivitas", style = MaterialTheme.typography.labelLarge)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ActivityLevel.entries.forEach { level ->
                FilterChip(
                    selected = selectedActivity == level,
                    onClick = { selectedActivity = level },
                    label = { Text("${level.label} (x${level.factor})") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text("Tujuan Berat Badan", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Goal.entries.forEach { goal ->
                FilterChip(
                    selected = selectedGoal == goal,
                    onClick = { selectedGoal = goal },
                    label = { Text(goal.label) }
                )
            }
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel.saveProfile(
                    gender = selectedGender,
                    ageText = ageText,
                    heightText = heightText,
                    weightText = weightText,
                    activityLevel = selectedActivity,
                    goal = selectedGoal
                )
            },
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Simpan & Hitung Target")
            }
        }
    }
}