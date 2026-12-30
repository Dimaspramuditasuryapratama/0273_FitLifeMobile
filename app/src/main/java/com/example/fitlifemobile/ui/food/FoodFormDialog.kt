package com.example.fitlifemobile.ui.food

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fitlifemobile.data.model.FoodLogDto
import com.example.fitlifemobile.data.model.MealType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FoodFormDialog(
    initialItem: FoodLogDto? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, calories: Int, mealType: MealType, logDate: String) -> Unit
) {
    var name by remember { mutableStateOf(initialItem?.foodName ?: "") }
    var caloriesText by remember { mutableStateOf(initialItem?.calories?.toString() ?: "") }
    var mealType by remember {
        mutableStateOf(initialItem?.let { MealType.fromValue(it.mealType) } ?: MealType.SARAPAN)
    }
    var logDate by remember {
        mutableStateOf(initialItem?.logDate?.take(10) ?: getTodayFormatted())
    }

    var nameError by remember { mutableStateOf<String?>(null) }
    var caloriesError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Wajib huruf (minimal 3 karakter), tanpa angka/simbol acak
    val foodNameRegex = remember { Regex("^[a-zA-ZÀ-ÿ\\s',.-]{3,60}$") }
    val dateRegex = remember { Regex("^\\d{4}-\\d{2}-\\d{2}$") }

    if (showDatePicker) {
        val todayMillis = remember { System.currentTimeMillis() }
        val thirtyDaysAgo = remember(todayMillis) {
            todayMillis - (30L * 24 * 60 * 60 * 1000)
        }
        val initialMillis = remember(logDate, todayMillis, thirtyDaysAgo) {
            val parsed = parseDateToMillis(logDate)
            if (parsed != null && parsed in thirtyDaysAgo..todayMillis) parsed else todayMillis
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    // Hanya boleh pilih 30 hari terakhir sampai hari ini
                    return utcTimeMillis in thirtyDaysAgo..todayMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    // Batasi dropdown tahun agar tahun lama/masa depan tidak bisa dipilih
                    return year in 2025..2026
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            logDate = formatMillisToDate(millis)
                            dateError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) "Tambah Makanan" else "Ubah Makanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. Nama Makanan
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text("Nama Makanan") },
                    placeholder = { Text("Misal: Nasi Goreng Telur") },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. Kalori
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            caloriesText = input
                            caloriesError = null
                        }
                    },
                    label = { Text("Kalori (kkal)") },
                    placeholder = { Text("1 - 5000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = caloriesError != null,
                    supportingText = caloriesError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 3. Tanggal (Read-only + DatePicker)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = logDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pilih tanggal"
                            )
                        },
                        isError = dateError != null,
                        supportingText = dateError?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }

                // 4. Waktu Makan
                Text("Waktu Makan", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MealType.entries.forEach { type ->
                        FilterChip(
                            selected = mealType == type,
                            onClick = { mealType = type },
                            label = { Text(type.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val cal = caloriesText.toIntOrNull()
                    var isValid = true

                    if (!foodNameRegex.matches(trimmedName)) {
                        nameError = "Minimal 3 huruf, tanpa angka atau simbol acak"
                        isValid = false
                    }

                    if (cal == null || cal !in 1..5000) {
                        caloriesError = "Masukkan kalori antara 1 - 5000 kkal"
                        isValid = false
                    }

                    if (!dateRegex.matches(logDate)) {
                        dateError = "Format tanggal tidak valid (YYYY-MM-DD)"
                        isValid = false
                    }

                    if (isValid && cal != null) {
                        onSave(trimmedName, cal, mealType, logDate)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun getTodayFormatted(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}

private fun formatMillisToDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

private fun parseDateToMillis(dateStr: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        sdf.parse(dateStr)?.time
    } catch (_: Exception) {
        null
    }
}