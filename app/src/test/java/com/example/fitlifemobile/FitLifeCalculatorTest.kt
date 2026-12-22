package com.example.fitlifemobile

import com.example.fitlifemobile.domain.ActivityLevel
import com.example.fitlifemobile.domain.FitLifeCalculator
import com.example.fitlifemobile.domain.Gender
import com.example.fitlifemobile.domain.Goal
import org.junit.Assert.assertEquals
import org.junit.Test

class FitLifeCalculatorTest {

    @Test
    fun calculateBmi_normalCategory() {
        val result = FitLifeCalculator.calculateBmi(weightKg = 65.0, heightCm = 170.0)
        assertEquals(22.5, result.bmi, 0.01)
        assertEquals("Normal", result.category)
    }

    @Test
    fun calculateBmi_underweightCategory() {
        val result = FitLifeCalculator.calculateBmi(weightKg = 45.0, heightCm = 170.0)
        assertEquals(15.6, result.bmi, 0.01)
        assertEquals("Kurus", result.category)
    }

    @Test
    fun calculateCalories_maleMaintain() {
        val result = FitLifeCalculator.calculateCalories(
            gender = Gender.PRIA,
            weightKg = 70.0,
            heightCm = 175.0,
            age = 22,
            activityLevel = ActivityLevel.SEDANG,
            goal = Goal.JAGA
        )
        // BMR = 10*70 + 6.25*175 - 5*22 + 5 = 1688.75 -> 1689
        assertEquals(1689, result.bmr)
        // TDEE = 1688.75 * 1.55 = 2617.56 -> 2618
        assertEquals(2618, result.tdee)
        assertEquals(2618, result.targetCalories)
    }
}