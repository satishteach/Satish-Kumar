package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SchoolProfile
import com.example.model.DailyCalculationResult
import com.example.model.JharkhandMdmConstants
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read app_name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Jharkhand MDM", appName)
    }

    @Test
    fun `verify mdm calculation logic with jharkhand norms`() {
        val profile = SchoolProfile(
            rateCookingPrimary = 5.45,
            rateCookingUpperPrimary = 8.17,
            rateRicePrimaryGrams = 100.0,
            rateRiceUpperPrimaryGrams = 150.0,
            rateEggPerUnit = 6.00
        )

        val result = DailyCalculationResult.calculate(
            primaryCount = 100,
            upperPrimaryCount = 50,
            eggCount = 150,
            profile = profile
        )

        // 100 * 0.100 = 10.0 kg rice for Primary
        assertEquals(10.0, result.ricePrimaryKg, 0.001)
        // 50 * 0.150 = 7.5 kg rice for Upper Primary
        assertEquals(7.5, result.riceUpperPrimaryKg, 0.001)
        // Total rice = 17.5 kg
        assertEquals(17.5, result.totalRiceKg, 0.001)

        // Cooking costs: 100 * 5.45 = 545.0
        assertEquals(545.0, result.cookingCostPrimary, 0.01)
        // Upper Primary: 50 * 8.17 = 408.50
        assertEquals(408.50, result.cookingCostUpperPrimary, 0.01)
        // Egg cost: 150 * 6.00 = 900.0
        assertEquals(900.0, result.eggCost, 0.01)
        // Total cooking cost: 545 + 408.5 + 900 = 1853.50
        assertEquals(1853.50, result.totalCookingCost, 0.01)
    }
}
