package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MdmDailyLog
import com.example.model.DailyCalculationResult
import com.example.model.MdmReportFormatter
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GreenPoshan
import com.example.ui.theme.SaffronSecondary
import com.example.ui.viewmodel.MdmViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyCalculatorScreen(
    viewModel: MdmViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedDate by viewModel.selectedDate.collectAsState()
    val menuItem by viewModel.currentMenuItem.collectAsState()
    val profile by viewModel.schoolProfile.collectAsState()
    val savedLog by viewModel.savedLogForSelectedDate.collectAsState()

    val pAttendance by viewModel.primaryAttendanceInput.collectAsState()
    val upAttendance by viewModel.upperPrimaryAttendanceInput.collectAsState()
    val eggCount by viewModel.eggCountInput.collectAsState()
    val remarks by viewModel.remarksInput.collectAsState()
    val cooksPresent by viewModel.cooksPresent.collectAsState()

    val calcResult by viewModel.liveCalculation.collectAsState()

    val scrollState = rememberScrollState()
    var showEditMenuDialog by remember { mutableStateOf(false) }

    // Date Picker Dialog Setup
    val cal = Calendar.getInstance()
    try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.parse(selectedDate)?.let { cal.time = it }
    } catch (e: Exception) {
        // use current
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val mStr = if (month + 1 < 10) "0${month + 1}" else "${month + 1}"
            val dStr = if (dayOfMonth < 10) "0$dayOfMonth" else "$dayOfMonth"
            viewModel.setDate("$year-$mStr-$dStr")
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Date Navigation & Selector Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.changeDateByDays(-1) },
                    modifier = Modifier.testTag("btn_prev_day")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous Day",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { datePickerDialog.show() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pick Date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedDate,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${menuItem.dayHindi} (${menuItem.dayOfWeek})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.changeDateByDays(1) },
                        modifier = Modifier.testTag("btn_next_day")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Day",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    if (selectedDate != todayStr) {
                        OutlinedButton(
                            onClick = { viewModel.setDate(todayStr) },
                            modifier = Modifier
                                .height(32.dp)
                                .padding(end = 4.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("आज", fontSize = 9.5.sp)
                        }
                    }
                }
            }
        }

        // 2. Saved Status Banner (if record exists for selected date)
        if (savedLog != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = GreenPoshan.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, GreenPoshan.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Saved",
                        tint = GreenPoshan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "इस दिनांक का रिकॉर्ड MDM पंजिका में दर्ज है",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = GreenPoshan
                        )
                        Text(
                            text = "कुल छात्र: ${savedLog!!.primaryAttendance + savedLog!!.upperPrimaryAttendance} | चावल: ${String.format(Locale.US, "%.3f", savedLog!!.totalRiceKg)} kg | व्यय: ₹${String.format(Locale.US, "%.2f", savedLog!!.totalCookingCost)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Official Jharkhand MDM Menu Card for Day
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AmberPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = "Menu",
                                tint = AmberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "आज का निर्धारित मेनू (${menuItem.dayHindi})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (menuItem.hasEggOrFruit) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AccentOrange.copy(alpha = 0.18f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AccentOrange.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Egg,
                                        contentDescription = "Egg Day",
                                        tint = AmberPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "अंडा/फल दिवस",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        IconButton(
                            onClick = { showEditMenuDialog = true },
                            modifier = Modifier.size(32.dp).testTag("btn_edit_menu_today")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Today's Menu",
                                tint = AmberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = menuItem.menuTitleHindi,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "सामग्री: ${menuItem.ingredients}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )

                if (menuItem.specialNote.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Note",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = menuItem.specialNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. Student Attendance Inputs (Primary, Upper Primary, Eggs)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "छात्र उपस्थिति प्रविष्टि (Student Attendance)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Primary (Class 1-5) Input
                AttendanceStepperCard(
                    title = "प्राथमिक (वर्ग 1 से 5)",
                    subtitle = "100g चावल • ₹${profile.rateCookingPrimary}/छात्र (नामांकन: ${profile.enrolledPrimary})",
                    value = pAttendance,
                    onValueChange = { viewModel.onPrimaryAttendanceChanged(it) },
                    onAdjust = { viewModel.adjustPrimaryAttendance(it) },
                    badgeColor = AmberPrimary,
                    testTag = "input_primary"
                )

                // Upper Primary (Class 6-8) Input
                AttendanceStepperCard(
                    title = "उच्च प्राथमिक (वर्ग 6 से 8)",
                    subtitle = "150g चावल • ₹${profile.rateCookingUpperPrimary}/छात्र (नामांकन: ${profile.enrolledUpperPrimary})",
                    value = upAttendance,
                    onValueChange = { viewModel.onUpperPrimaryAttendanceChanged(it) },
                    onAdjust = { viewModel.adjustUpperPrimaryAttendance(it) },
                    badgeColor = SaffronSecondary,
                    testTag = "input_upper_primary"
                )

                // Total Attendance Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "कुल लाभान्वित छात्र (Total Attendance):",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${calcResult.totalStudents} छात्र",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Egg / Fruit Distribution Counter
                AttendanceStepperCard(
                    title = "अंडा / फल वितरित संख्या (Egg / Fruit)",
                    subtitle = "दर: ₹${profile.rateEggPerUnit}/नग (${if (menuItem.hasEggOrFruit) "आज मेनू में शामिल है" else "वैकल्पिक/अन्य दिन"})",
                    value = eggCount,
                    onValueChange = { viewModel.onEggCountChanged(it) },
                    onAdjust = { viewModel.adjustEggCount(it) },
                    badgeColor = AccentOrange,
                    testTag = "input_eggs"
                )

                // Cooks Present & Names List
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = "Cooks",
                                tint = AmberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "उपस्थित रसोइया/संयोजिका संख्या:",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onCooksPresentChanged(cooksPresent - 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus Cook", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "$cooksPresent",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { viewModel.onCooksPresentChanged(cooksPresent + 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Cook", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (profile.cookList.isNotEmpty()) {
                        Text(
                            text = "पंजीकृत रसोइया (${profile.cookList.size}): ${profile.cooksNames}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.5.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { viewModel.onRemarksChanged(it) },
                    label = { Text("टिप्पणी / विशेष विवरण (वैकल्पिक)") },
                    placeholder = { Text("उदा. भोजन शुद्ध एवं गुणवत्तापूर्ण बना...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 2
                )
            }
        }

        // 5. Dynamic Calculations Summary (Rice, Cooking Cost, Ingredients)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "दैनिक गणना परिणाम (Calculation Summary)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Highlight Row: Total Rice & Total Cooking Cost
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Total Rice Card
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "कुल आवश्यक चावल",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.3f", calcResult.totalRiceKg)} kg",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "प्राथ: ${String.format(Locale.US, "%.2f", calcResult.ricePrimaryKg)}k | उच्च: ${String.format(Locale.US, "%.2f", calcResult.riceUpperPrimaryKg)}k",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Total Cooking Cost Card
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = GreenPoshan.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GreenPoshan.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "कुल कुक-कम-कॉस्ट",
                                style = MaterialTheme.typography.labelMedium,
                                color = GreenPoshan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${String.format(Locale.US, "%.2f", calcResult.totalCookingCost)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = GreenPoshan
                            )
                            Text(
                                text = "भोजन: ₹${String.format(Locale.US, "%.0f", calcResult.cookingCostPrimary + calcResult.cookingCostUpperPrimary)} + अंडा: ₹${String.format(Locale.US, "%.0f", calcResult.eggCost)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                // Itemized Ingredients Breakdown Table
                Text(
                    text = "निर्धारित मानक अनुसार आवश्यक सामग्री (झारखंड मापदंड):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                IngredientRowItem(
                    nameHindi = "1. चावल (खाद्यान्न)",
                    normText = "प्राथमिक 100g • उच्च प्रा. 150g",
                    totalValue = "${String.format(Locale.US, "%.3f", calcResult.totalRiceKg)} kg (${String.format(Locale.US, "%.0f", calcResult.totalRiceGrams)} g)"
                )

                IngredientRowItem(
                    nameHindi = "2. दाल (अरहर/चना/मिश्रित)",
                    normText = "प्राथमिक 20g • उच्च प्रा. 30g",
                    totalValue = "${String.format(Locale.US, "%.3f", calcResult.totalDalKg)} kg"
                )

                IngredientRowItem(
                    nameHindi = "3. हरी एवं मौसमी सब्जियां",
                    normText = "प्राथमिक 50g • उच्च प्रा. 75g",
                    totalValue = "${String.format(Locale.US, "%.3f", calcResult.totalVegKg)} kg"
                )

                IngredientRowItem(
                    nameHindi = "4. खाद्य तेल / वसा (Oil)",
                    normText = "प्राथमिक 5g • उच्च प्रा. 7.5g",
                    totalValue = "${String.format(Locale.US, "%.3f", calcResult.totalOilKg)} kg (${String.format(Locale.US, "%.0f", calcResult.totalOilKg * 1000)} ml)"
                )

                if (calcResult.eggCount > 0) {
                    IngredientRowItem(
                        nameHindi = "5. उबला अंडा / मौसमी फल",
                        normText = "₹${profile.rateEggPerUnit}/नग दर से",
                        totalValue = "${calcResult.eggCount} नग (₹${String.format(Locale.US, "%.2f", calcResult.eggCost)})"
                    )
                }

                IngredientRowItem(
                    nameHindi = "6. नमक, मसाले व ईंधन (LPG/काष्ठ)",
                    normText = "कुक-कम-कॉस्ट से आच्छादित",
                    totalValue = "₹${String.format(Locale.US, "%.2f", calcResult.saltAndMasalaCostEstimated + calcResult.fuelLpgCostEstimated)} अनुमानित"
                )
            }
        }

        // 6. Action Buttons: Save Daily Log, Share WhatsApp, Copy SMS
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Save Daily Log Button
            Button(
                onClick = { viewModel.saveCurrentDayLog() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_save_daily_log"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (savedLog != null) "MDM पंजिका अपडेट करें (Update Log)" else "MDM पंजिका में सुरक्षित करें (Save Log)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // WhatsApp Report Share Button
                OutlinedButton(
                    onClick = {
                        val currentLog = savedLog ?: MdmDailyLog(
                            date = selectedDate,
                            dayOfWeek = menuItem.dayOfWeek,
                            balvatikaAttendance = 0,
                            primaryAttendance = calcResult.primaryCount,
                            upperPrimaryAttendance = calcResult.upperPrimaryCount,
                            costBalvatika = 0.0,
                            costPrimary = calcResult.cookingCostPrimary,
                            costUpperPrimary = calcResult.cookingCostUpperPrimary,
                            totalCost = calcResult.totalCookingCost,
                            grainBalvatikaKg = 0.0,
                            grainPrimaryKg = calcResult.ricePrimaryKg,
                            grainUpperPrimaryKg = calcResult.riceUpperPrimaryKg,
                            totalGrainKg = calcResult.totalRiceKg,
                            eggsDistributed = calcResult.eggCount,
                            menuServed = menuItem.menuTitleHindi,
                            cooksPresent = cooksPresent,
                            remarks = remarks
                        )
                        val text = MdmReportFormatter.generateDailyWhatsAppMessage(currentLog, profile, menuItem)
                        shareText(context, text, "झारखंड MDM दैनिक रिपोर्ट")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_share_whatsapp"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = GreenPoshan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp रिपोर्ट",
                        color = GreenPoshan,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Copy Official SMS format Button
                OutlinedButton(
                    onClick = {
                        val currentLog = savedLog ?: MdmDailyLog(
                            date = selectedDate,
                            dayOfWeek = menuItem.dayOfWeek,
                            balvatikaAttendance = 0,
                            primaryAttendance = calcResult.primaryCount,
                            upperPrimaryAttendance = calcResult.upperPrimaryCount,
                            costBalvatika = 0.0,
                            costPrimary = calcResult.cookingCostPrimary,
                            costUpperPrimary = calcResult.cookingCostUpperPrimary,
                            totalCost = calcResult.totalCookingCost,
                            grainBalvatikaKg = 0.0,
                            grainPrimaryKg = calcResult.ricePrimaryKg,
                            grainUpperPrimaryKg = calcResult.riceUpperPrimaryKg,
                            totalGrainKg = calcResult.totalRiceKg,
                            eggsDistributed = calcResult.eggCount,
                            menuServed = menuItem.menuTitleHindi
                        )
                        val sms = MdmReportFormatter.generateDailySmsText(currentLog, profile)
                        copyToClipboard(context, sms, "दैनिक MDM SMS फॉर्मेट कॉपी हुआ!")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_copy_sms"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy SMS",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "दैनिक SMS कॉपी",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showEditMenuDialog) {
            EditDayMenuDialog(
                dayName = menuItem.dayOfWeek.uppercase(),
                currentMenuItem = menuItem,
                onDismiss = { showEditMenuDialog = false },
                onSave = { newTitle, hasEgg, ingr ->
                    viewModel.updateWeeklyMenuItem(
                        dayKey = menuItem.dayOfWeek.uppercase(),
                        menuTitleHindi = newTitle,
                        hasEggOrFruit = hasEgg,
                        ingredients = ingr
                    )
                    showEditMenuDialog = false
                    Toast.makeText(context, "आज का मेनू अपडेट हुआ!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun EditDayMenuDialog(
    dayName: String,
    currentMenuItem: com.example.model.WeeklyMenuItem,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf(currentMenuItem.menuTitleHindi) }
    var hasEgg by remember { mutableStateOf(currentMenuItem.hasEggOrFruit) }
    var ingredients by remember { mutableStateOf(currentMenuItem.ingredients) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = AmberPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("मेनू संपादित करें (${currentMenuItem.dayHindi})", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("भोजन विवरण (Menu Title)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = false,
                    maxLines = 3
                )

                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("सामग्री (Ingredients)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = false,
                    maxLines = 2
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Egg, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("क्या आज अंडा/फल देना है?", style = MaterialTheme.typography.bodyMedium)
                    }

                    Switch(
                        checked = hasEgg,
                        onCheckedChange = { hasEgg = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AccentOrange)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), hasEgg, ingredients.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
            ) {
                Text("सुरक्षित करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}

@Composable
private fun AttendanceStepperCard(
    title: String,
    subtitle: String,
    value: String,
    onValueChange: (String) -> Unit,
    onAdjust: (Int) -> Unit,
    badgeColor: Color,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Quick minus buttons
                QuickStepButton(label = "-5", onClick = { onAdjust(-5) })
                QuickStepButton(label = "-1", onClick = { onAdjust(-1) })

                // Input Text Field
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(testTag),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                // Quick plus buttons
                QuickStepButton(label = "+1", onClick = { onAdjust(1) })
                QuickStepButton(label = "+5", onClick = { onAdjust(5) })
            }
        }
    }
}

@Composable
private fun QuickStepButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun IngredientRowItem(
    nameHindi: String,
    normText: String,
    totalValue: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nameHindi,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = normText,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 8.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = totalValue,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun shareText(context: Context, text: String, title: String) {
    try {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "साझा करने में त्रुटि: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun copyToClipboard(context: Context, text: String, message: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("MDM Report", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
