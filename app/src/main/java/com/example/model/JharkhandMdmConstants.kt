package com.example.model

data class WeeklyMenuItem(
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val dayHindi: String, // "सोमवार", "मंगलवार", etc.
    val menuTitleHindi: String,
    val menuTitleEnglish: String,
    val hasEggOrFruit: Boolean,
    val ingredients: String, // "चावल, अरहर दाल, मौसमी हरी सब्जी"
    val specialNote: String = ""
)

object JharkhandMdmConstants {

    val DISTRICTS = listOf(
        "Ranchi (राँची)",
        "Dhanbad (धनबाद)",
        "Bokaro (बोकारो)",
        "East Singhbhum (पूर्वी सिंहभूम - जमशेदपुर)",
        "West Singhbhum (पश्चिमी सिंहभूम - चाईबासा)",
        "Saraikela Kharsawan (सरायकेला खरसावां)",
        "Palamu (पलामू - मेदिनीनगर)",
        "Garhwa (गढ़वा)",
        "Latehar (लातेहार)",
        "Hazaribagh (हज़ारीबाग)",
        "Ramgarh (रामगढ़)",
        "Chatra (चतरा)",
        "Koderma (कोडरमा)",
        "Giridih (गिरिडीह)",
        "Deoghar (देवघर)",
        "Dumka (दुमका)",
        "Godda (गोड्डा)",
        "Sahibganj (साहिबगंज)",
        "Pakur (पाकुड़)",
        "Jamtara (जामताड़ा)",
        "Gumla (गुमला)",
        "Lohardaga (लोहरदगा)",
        "Simdega (सिमडेगा)",
        "Khunti (खूंटी)"
    )

    val WEEKLY_MENU = mapOf(
        "MONDAY" to WeeklyMenuItem(
            dayOfWeek = "Monday",
            dayHindi = "सोमवार",
            menuTitleHindi = "चावल, दाल, हरी सब्जी + उबला अंडा / मौसमी फल",
            menuTitleEnglish = "Rice, Dal, Green Mixed Vegetables + Boiled Egg / Fruit",
            hasEggOrFruit = true,
            ingredients = "चावल, अरहर/चना दाल, मौसमी हरी सब्जियां, उबला अंडा/केला",
            specialNote = "अंडा/फल वितरण दिवस (Egg/Fruit Day)"
        ),
        "TUESDAY" to WeeklyMenuItem(
            dayOfWeek = "Tuesday",
            dayHindi = "मंगलवार",
            menuTitleHindi = "चावल, चना दाल / सोयाबीन बड़ी और आलू की सब्जी",
            menuTitleEnglish = "Rice, Chana Dal / Soyabean Chunks & Potato Curry",
            hasEggOrFruit = false,
            ingredients = "चावल, चना दाल/सोयाबीन, आलू, हरी मिर्च, टमाटर",
            specialNote = "प्रोटीन युक्त सोयाबीन बड़ी"
        ),
        "WEDNESDAY" to WeeklyMenuItem(
            dayOfWeek = "Wednesday",
            dayHindi = "बुधवार",
            menuTitleHindi = "चावल, दाल, हरी पत्तेदार मिश्रित सब्जी",
            menuTitleEnglish = "Rice, Dal, Green Leafy Mixed Vegetables",
            hasEggOrFruit = false,
            ingredients = "चावल, मिश्रित दाल, पालक/साग, मौसमी सब्जियां",
            specialNote = "आयरन युक्त पत्तेदार सब्जियां"
        ),
        "THURSDAY" to WeeklyMenuItem(
            dayOfWeek = "Thursday",
            dayHindi = "गुरुवार",
            menuTitleHindi = "मिश्रित पौष्टिक खिचड़ी, चोखा, पापड़ / अचार",
            menuTitleEnglish = "Nutritious Veg Khichdi, Chokha, Papad / Pickle",
            hasEggOrFruit = false,
            ingredients = "चावल, मूंग/अरहर दाल, गाजर/मटर/सब्जी, आलू चोखा, पापड़",
            specialNote = "स्वादिष्ट पौष्टिक खिचड़ी"
        ),
        "FRIDAY" to WeeklyMenuItem(
            dayOfWeek = "Friday",
            dayHindi = "शुक्रवार",
            menuTitleHindi = "चावल, दाल, हरी सब्जी + उबला अंडा / मौसमी फल",
            menuTitleEnglish = "Rice, Dal, Green Vegetables + Boiled Egg / Fruit",
            hasEggOrFruit = true,
            ingredients = "चावल, दाल, ताज़ा मौसमी सब्जी, उबला अंडा/सेब/केला",
            specialNote = "अंडा/फल वितरण दिवस (Egg/Fruit Day)"
        ),
        "SATURDAY" to WeeklyMenuItem(
            dayOfWeek = "Saturday",
            dayHindi = "शनिवार",
            menuTitleHindi = "चावल, सोयाबीन बड़ी-आलू करी / वेज पुलाव",
            menuTitleEnglish = "Rice, Soya Chunk Curry / Veg Pulao & Salad",
            hasEggOrFruit = false,
            ingredients = "चावल, सोयाबीन, आलू, टमाटर, प्याज, हरी धनिया",
            specialNote = "शनिवार विशेष भोजन"
        ),
        "SUNDAY" to WeeklyMenuItem(
            dayOfWeek = "Sunday",
            dayHindi = "रविवार",
            menuTitleHindi = "साप्ताहिक अवकाश (School Holiday)",
            menuTitleEnglish = "Weekly Holiday",
            hasEggOrFruit = false,
            ingredients = "अवकाश (No MDM)",
            specialNote = "विद्यालय बंद"
        )
    )

    fun getMenuItemForDay(dayNameUpper: String): WeeklyMenuItem {
        return WEEKLY_MENU[dayNameUpper] ?: WEEKLY_MENU["MONDAY"]!!
    }

    // Default Norms (in Grams per child)
    const val DEFAULT_RICE_PRIMARY_GRAMS = 100.0 // 100g
    const val DEFAULT_RICE_UPPER_GRAMS = 150.0 // 150g

    const val DEFAULT_DAL_PRIMARY_GRAMS = 20.0 // 20g
    const val DEFAULT_DAL_UPPER_GRAMS = 30.0 // 30g

    const val DEFAULT_VEG_PRIMARY_GRAMS = 50.0 // 50g
    const val DEFAULT_VEG_UPPER_GRAMS = 75.0 // 75g

    const val DEFAULT_OIL_PRIMARY_GRAMS = 5.0 // 5g
    const val DEFAULT_OIL_UPPER_GRAMS = 7.5 // 7.5g

    // Default Rates (in Rupees ₹ per child)
    const val DEFAULT_COOKING_COST_PRIMARY = 5.45
    const val DEFAULT_COOKING_COST_UPPER = 8.17
    const val DEFAULT_EGG_RATE = 6.00
}
