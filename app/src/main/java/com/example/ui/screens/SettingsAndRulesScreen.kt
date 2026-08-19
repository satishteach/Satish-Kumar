package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolProfile
import com.example.model.JharkhandMdmConstants
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GreenPoshan
import com.example.ui.theme.SaffronSecondary
import com.example.ui.viewmodel.MdmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndRulesScreen(
    viewModel: MdmViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentProfile by viewModel.schoolProfile.collectAsState()

    var schoolName by remember(currentProfile) { mutableStateOf(currentProfile.schoolName) }
    var udiseCode by remember(currentProfile) { mutableStateOf(currentProfile.udiseCode) }
    var district by remember(currentProfile) { mutableStateOf(currentProfile.district) }
    var block by remember(currentProfile) { mutableStateOf(currentProfile.block) }
    var cluster by remember(currentProfile) { mutableStateOf(currentProfile.cluster) }
    var headmasterName by remember(currentProfile) { mutableStateOf(currentProfile.headmasterName) }
    var mobileNumber by remember(currentProfile) { mutableStateOf(currentProfile.mobileNumber) }

    var enrolledPrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.enrolledPrimary.toString()) }
    var enrolledUpperText by remember(currentProfile) { mutableStateOf(currentProfile.enrolledUpperPrimary.toString()) }

    var rateCookingPrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.rateCookingPrimary.toString()) }
    var rateCookingUpperText by remember(currentProfile) { mutableStateOf(currentProfile.rateCookingUpperPrimary.toString()) }
    var rateRicePrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.rateRicePrimaryGrams.toString()) }
    var rateRiceUpperText by remember(currentProfile) { mutableStateOf(currentProfile.rateRiceUpperPrimaryGrams.toString()) }
    var rateEggText by remember(currentProfile) { mutableStateOf(currentProfile.rateEggPerUnit.toString()) }
    var initialOpeningStockText by remember(currentProfile) { mutableStateOf(currentProfile.initialOpeningStockKg.toString()) }

    var districtDropdownExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. School Information Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AmberPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "School",
                            tint = AmberPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "विद्यालय विवरण (School Profile)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("विद्यालय का नाम (School Name)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_school_name"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = udiseCode,
                        onValueChange = { udiseCode = it },
                        label = { Text("U-DISE कोड (11 अंक)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_udise"),
                        singleLine = true
                    )

                    // District Dropdown
                    Box(modifier = Modifier.weight(1.2f)) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("जिला (District)") },
                            trailingIcon = {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select District")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { districtDropdownExpanded = true }
                        )

                        DropdownMenu(
                            expanded = districtDropdownExpanded,
                            onDismissRequest = { districtDropdownExpanded = false }
                        ) {
                            JharkhandMdmConstants.DISTRICTS.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        district = d
                                        districtDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = block,
                        onValueChange = { block = it },
                        label = { Text("प्रखंड (Block)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = cluster,
                        onValueChange = { cluster = it },
                        label = { Text("संकुल (Cluster)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = headmasterName,
                        onValueChange = { headmasterName = it },
                        label = { Text("प्रधानाध्यापक/प्रभारी") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = { Text("मोबाइल नंबर") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Enrolment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = enrolledPrimaryText,
                        onValueChange = { enrolledPrimaryText = it },
                        label = { Text("कुल नामांकित (1-5)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = enrolledUpperText,
                        onValueChange = { enrolledUpperText = it },
                        label = { Text("कुल नामांकित (6-8)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        // 2. MDM Government Rates & Norms Configuration
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SaffronSecondary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Rates",
                            tint = SaffronSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "सरकारी दर एवं मानक (Govt. Rates & Norms)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Cooking Cost Rates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rateCookingPrimaryText,
                        onValueChange = { rateCookingPrimaryText = it },
                        label = { Text("प्राथ. कुकिंग कॉस्ट (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = rateCookingUpperText,
                        onValueChange = { rateCookingUpperText = it },
                        label = { Text("उच्च प्राथ. लागत (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Rice Quantity Grams
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rateRicePrimaryText,
                        onValueChange = { rateRicePrimaryText = it },
                        label = { Text("प्राथ. चावल (Grams)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = rateRiceUpperText,
                        onValueChange = { rateRiceUpperText = it },
                        label = { Text("उच्च प्राथ. चावल (Grams)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Egg Rate & Opening Stock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rateEggText,
                        onValueChange = { rateEggText = it },
                        label = { Text("अंडा/फल दर (₹/नग)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = initialOpeningStockText,
                        onValueChange = { initialOpeningStockText = it },
                        label = { Text("प्रारंभिक स्टॉक (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Save Settings Button
                Button(
                    onClick = {
                        val updated = currentProfile.copy(
                            schoolName = schoolName,
                            udiseCode = udiseCode,
                            district = district,
                            block = block,
                            cluster = cluster,
                            headmasterName = headmasterName,
                            mobileNumber = mobileNumber,
                            enrolledPrimary = enrolledPrimaryText.toIntOrNull() ?: currentProfile.enrolledPrimary,
                            enrolledUpperPrimary = enrolledUpperText.toIntOrNull() ?: currentProfile.enrolledUpperPrimary,
                            rateCookingPrimary = rateCookingPrimaryText.toDoubleOrNull() ?: currentProfile.rateCookingPrimary,
                            rateCookingUpperPrimary = rateCookingUpperText.toDoubleOrNull() ?: currentProfile.rateCookingUpperPrimary,
                            rateRicePrimaryGrams = rateRicePrimaryText.toDoubleOrNull() ?: currentProfile.rateRicePrimaryGrams,
                            rateRiceUpperPrimaryGrams = rateRiceUpperText.toDoubleOrNull() ?: currentProfile.rateRiceUpperPrimaryGrams,
                            rateEggPerUnit = rateEggText.toDoubleOrNull() ?: currentProfile.rateEggPerUnit,
                            initialOpeningStockKg = initialOpeningStockText.toDoubleOrNull() ?: currentProfile.initialOpeningStockKg
                        )
                        viewModel.updateSchoolProfile(updated)
                        Toast.makeText(context, "सेटिंग्स सफलतापूर्वक सुरक्षित हुईं!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_save_settings"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save Settings", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("सेटिंग्स सुरक्षित करें (Save Profile & Rates)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Official Jharkhand MDM Weekly Menu Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GreenPoshan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Menu Book",
                            tint = GreenPoshan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "झारखंड MDM आधिकारिक साप्ताहिक मेनू चार्ट",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY").forEach { dayKey ->
                    val m = JharkhandMdmConstants.WEEKLY_MENU[dayKey]!!
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (m.hasEggOrFruit) AccentOrange.copy(alpha = 0.2f) else AmberPrimary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = m.dayHindi,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (m.hasEggOrFruit) AccentOrange else AmberPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = m.menuTitleHindi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = m.ingredients,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            if (m.hasEggOrFruit) {
                                Icon(
                                    imageVector = Icons.Default.Egg,
                                    contentDescription = "Egg Day",
                                    tint = AccentOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. PM POSHAN Nutrition Norms & Calorie Guidelines
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "पोषण मापदंड एवं दिशा-निर्देश (Nutrition Norms)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = AmberPrimary.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("प्राथमिक (वर्ग 1-5)", fontWeight = FontWeight.Bold, color = AmberPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• ऊर्जा: 450 Kcal", fontSize = 12.sp)
                            Text("• प्रोटीन: 12 Grams", fontSize = 12.sp)
                            Text("• खाद्यान्न: 100g चावल", fontSize = 12.sp)
                            Text("• दाल: 20g | सब्जी: 50g", fontSize = 12.sp)
                            Text("• तेल व वसा: 5g", fontSize = 12.sp)
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = GreenPoshan.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GreenPoshan.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("उच्च प्राथमिक (वर्ग 6-8)", fontWeight = FontWeight.Bold, color = GreenPoshan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• ऊर्जा: 700 Kcal", fontSize = 12.sp)
                            Text("• प्रोटीन: 20 Grams", fontSize = 12.sp)
                            Text("• खाद्यान्न: 150g चावल", fontSize = 12.sp)
                            Text("• दाल: 30g | सब्जी: 75g", fontSize = 12.sp)
                            Text("• तेल व वसा: 7.5g", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "💡 विशेष निर्देश: प्रत्येक सोमवार व शुक्रवार को उबला अंडा / शाकाहारी बच्चों को मौसमी फल अनिवार्य रूप से वितरित करें। हाथ धुलाई एवं साफ-सफाई का विशेष ध्यान रखें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        itemSpacer()
    }
}

@Composable
private fun itemSpacer() {
    Spacer(modifier = Modifier.height(24.dp))
}
