package com.example.model

import com.example.data.model.SchoolProfile

data class DailyCalculationResult(
    val primaryCount: Int,
    val upperPrimaryCount: Int,
    val totalStudents: Int,
    val eggCount: Int,
    // Rice
    val ricePrimaryKg: Double,
    val riceUpperPrimaryKg: Double,
    val totalRiceKg: Double,
    val totalRiceGrams: Double,
    // Cooking Cost
    val cookingCostPrimary: Double,
    val cookingCostUpperPrimary: Double,
    val eggCost: Double,
    val totalCookingCost: Double,
    // Ingredient Breakdown
    val dalPrimaryKg: Double,
    val dalUpperPrimaryKg: Double,
    val totalDalKg: Double,
    val vegPrimaryKg: Double,
    val vegUpperPrimaryKg: Double,
    val totalVegKg: Double,
    val oilPrimaryKg: Double,
    val oilUpperPrimaryKg: Double,
    val totalOilKg: Double,
    val saltAndMasalaCostEstimated: Double,
    val fuelLpgCostEstimated: Double
) {
    companion object {
        fun calculate(
            primaryCount: Int,
            upperPrimaryCount: Int,
            eggCount: Int,
            profile: SchoolProfile
        ): DailyCalculationResult {
            val totalStudents = primaryCount + upperPrimaryCount

            val ricePKg = (primaryCount * profile.rateRicePrimaryGrams) / 1000.0
            val riceUPKg = (upperPrimaryCount * profile.rateRiceUpperPrimaryGrams) / 1000.0
            val totalRiceKg = ricePKg + riceUPKg

            val ccP = primaryCount * profile.rateCookingPrimary
            val ccUP = upperPrimaryCount * profile.rateCookingUpperPrimary
            val eggC = eggCount * profile.rateEggPerUnit
            val totalCC = ccP + ccUP + eggC

            val dalPKg = (primaryCount * JharkhandMdmConstants.DEFAULT_DAL_PRIMARY_GRAMS) / 1000.0
            val dalUPKg = (upperPrimaryCount * JharkhandMdmConstants.DEFAULT_DAL_UPPER_GRAMS) / 1000.0
            val totalDal = dalPKg + dalUPKg

            val vegPKg = (primaryCount * JharkhandMdmConstants.DEFAULT_VEG_PRIMARY_GRAMS) / 1000.0
            val vegUPKg = (upperPrimaryCount * JharkhandMdmConstants.DEFAULT_VEG_UPPER_GRAMS) / 1000.0
            val totalVeg = vegPKg + vegUPKg

            val oilPKg = (primaryCount * JharkhandMdmConstants.DEFAULT_OIL_PRIMARY_GRAMS) / 1000.0
            val oilUPKg = (upperPrimaryCount * JharkhandMdmConstants.DEFAULT_OIL_UPPER_GRAMS) / 1000.0
            val totalOil = oilPKg + oilUPKg

            val saltMasala = totalStudents * 0.45
            val fuelCost = totalStudents * 0.75

            return DailyCalculationResult(
                primaryCount = primaryCount,
                upperPrimaryCount = upperPrimaryCount,
                totalStudents = totalStudents,
                eggCount = eggCount,
                ricePrimaryKg = ricePKg,
                riceUpperPrimaryKg = riceUPKg,
                totalRiceKg = totalRiceKg,
                totalRiceGrams = totalRiceKg * 1000.0,
                cookingCostPrimary = ccP,
                cookingCostUpperPrimary = ccUP,
                eggCost = eggC,
                totalCookingCost = totalCC,
                dalPrimaryKg = dalPKg,
                dalUpperPrimaryKg = dalUPKg,
                totalDalKg = totalDal,
                vegPrimaryKg = vegPKg,
                vegUpperPrimaryKg = vegUPKg,
                totalVegKg = totalVeg,
                oilPrimaryKg = oilPKg,
                oilUpperPrimaryKg = oilUPKg,
                totalOilKg = totalOil,
                saltAndMasalaCostEstimated = saltMasala,
                fuelLpgCostEstimated = fuelCost
            )
        }
    }
}
