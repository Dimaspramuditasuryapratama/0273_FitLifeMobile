package com.example.fitlifemobile.domain

import kotlin.math.roundToInt

enum class Gender(val label: String) {
    PRIA("Pria"),
    WANITA("Wanita")
}

enum class ActivityLevel(val id: Int, val label: String, val factor: Double) {
    SANGAT_JARANG(1, "Sangat jarang", 1.2),
    RINGAN(2, "Ringan", 1.375),
    SEDANG(3, "Sedang", 1.55),
    AKTIF(4, "Aktif", 1.725),
    SANGAT_AKTIF(5, "Sangat aktif", 1.9)
}

enum class Goal(val id: Int, val label: String, val adjustment: Int) {
    TURUNKAN(1, "Turunkan", -500),
    JAGA(2, "Jaga", 0),
    NAIKKAN(3, "Naikkan", 500)
}

data class BmiResult(
    val bmi: Double,
    val category: String
)

data class CalorieResult(
    val bmr: Int,
    val tdee: Int,
    val targetCalories: Int
)

object FitLifeCalculator {

    /**
     * Menghitung Indeks Massa Tubuh (IMT) = berat (kg) / (tinggi (m))^2
     */
    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult {
        val heightM = heightCm / 100.0
        val rawBmi = weightKg / (heightM * heightM)
        val roundedBmi = (rawBmi * 10.0).roundToInt() / 10.0

        val category = when {
            roundedBmi < 18.5 -> "Kurus"
            roundedBmi < 25.0 -> "Normal"
            roundedBmi < 30.0 -> "Gemuk"
            else -> "Obesitas"
        }
        return BmiResult(bmi = roundedBmi, category = category)
    }

    /**
     * Menghitung BMR dengan rumus Mifflin-St Jeor, lalu TDEE & Target Kalori
     */
    fun calculateCalories(
        gender: Gender,
        weightKg: Double,
        heightCm: Double,
        age: Int,
        activityLevel: ActivityLevel,
        goal: Goal
    ): CalorieResult {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val bmrRaw = when (gender) {
            Gender.PRIA -> base + 5.0
            Gender.WANITA -> base - 161.0
        }
        val bmr = bmrRaw.roundToInt()
        val tdee = (bmrRaw * activityLevel.factor).roundToInt()

        val rawTarget = tdee + goal.adjustment
        // Batas aman minimum sesuai kaidah nutrisi (Pria 1500, Wanita 1200)
        val minSafe = if (gender == Gender.PRIA) 1500 else 1200
        val targetCalories = maxOf(rawTarget, minSafe)

        return CalorieResult(
            bmr = bmr,
            tdee = tdee,
            targetCalories = targetCalories
        )
    }
}