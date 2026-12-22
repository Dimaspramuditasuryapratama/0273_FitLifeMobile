package com.example.fitlifemobile.domain

import android.util.Patterns

object InputValidators {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi"
            trimmed.length < 3 -> "Nama minimal 3 karakter"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> "Format email tidak valid"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Kata sandi wajib diisi"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            else -> null
        }
    }

    fun validateAge(ageText: String): String? {
        val age = ageText.toIntOrNull()
        return when {
            age == null -> "Usia harus berupa angka"
            age !in 18..99 -> "Usia harus antara 18 - 99 tahun"
            else -> null
        }
    }

    fun validateHeightCm(heightText: String): String? {
        val height = heightText.toDoubleOrNull()
        return when {
            height == null -> "Tinggi badan harus berupa angka"
            height !in 100.0..250.0 -> "Tinggi badan harus antara 100 - 250 cm"
            else -> null
        }
    }

    fun validateWeightKg(weightText: String): String? {
        val weight = weightText.toDoubleOrNull()
        return when {
            weight == null -> "Berat badan harus berupa angka"
            weight !in 25.0..300.0 -> "Berat badan harus antara 25 - 300 kg"
            else -> null
        }
    }
}