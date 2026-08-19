package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MdmDailyLog
import com.example.model.MdmReportFormatter
import com.example.model.MonthlyMdmSummary
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GreenPoshan
import com.example.ui.theme.SaffronSecondary
import com.example.ui.viewmodel.MdmViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportScreen(
    viewModel: MdmViewModel,
    onNavigateToDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val summary by viewModel.monthlySummary.collectAsState()
    val profile by viewModel.schoolProfile.collectAsState()
    val monthPrefix by viewModel.selectedMonthPrefix.collectAsState()

    var showMcrDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<MdmDailyLog?>(null) }
    var showWorkingDaysDialog by remember { mutableStateOf(false) }
    var showBalancesDialog by remember { mutableStateOf(false) }
    var holidayToggleLog by remember { mutableStateOf<MdmDailyLog?>(null) }

    val monthNames = listOf(
        "01" to "जनवरी", "02" to "फरवरी", "03" to "मार्च",
        "04" to "अप्रैल", "05" to "मई", "06" to "जून",
        "07" to "जुलाई", "08" to "अगस्त", "09" to "सितम्बर",
        "10" to "अक्टूबर", "11" to "नवम्बर", "12" to "दिसम्बर"
    )

    val currentYear = monthPrefix.split("-").getOrNull(0)?.toIntOrNull() ?: 2026
    val currentMonthNum = monthPrefix.split("-").getOrNull(1) ?: "07"

    val monthScrollState = rememberScrollState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 1. Month & Year Selector Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    // Year Row with Prev/Next Year
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = {
                            viewModel.setMonthPrefix(currentYear - 1, currentMonthNum.toIntOrNull() ?: 7)
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Year")
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Calendar",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${summary.monthName} $currentYear",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(onClick = {
                            viewModel.setMonthPrefix(currentYear + 1, currentMonthNum.toIntOrNull() ?: 7)
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next Year")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Month Chips (Horizontal Scroll)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(monthScrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        monthNames.forEach { (mCode, mHindi) ->
                            val isSelected = currentMonthNum == mCode
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    viewModel.setMonthPrefix(currentYear, mCode.toInt())
                                },
                                label = {
                                    Text(
                                        text = mHindi,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Official PDF Export Highlight Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((-6).dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                shadowElevation = 2.dp,
                                color = Color.White,
                                modifier = Modifier
                                    .size(36.dp)
                                    .border(1.dp, GreenPoshan.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_jharkhand),
                                    contentDescription = "Government of Jharkhand Emblem",
                                    modifier = Modifier.size(36.dp).padding(2.dp)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                shadowElevation = 2.dp,
                                color = Color.White,
                                modifier = Modifier
                                    .size(34.dp)
                                    .border(1.dp, AmberPrimary.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_pm_poshan),
                                    contentDescription = "PM POSHAN Logo",
                                    modifier = Modifier.size(34.dp).padding(2.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ऑफिशियल 2-पेज MDM मासिक PDF रिपोर्ट",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "दैनिक प्रपत्र (1-31 दिन) + मासिक प्रपत्र (MCR टेबल 1 से 6)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.exportAndShareMonthlyPdf(context)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_export_pdf_share"),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF शेयर / डाउनलोड", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.exportAndViewMonthlyPdf(context)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_export_pdf_view"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "View",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF देखें", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. High-Level Monthly Metrics Grid
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        Text(
                            text = "मासिक सारांश विवरणी (Monthly Progress)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedButton(
                            onClick = { showWorkingDaysDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_edit_working_days")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Working Days", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("कार्य दिवस बदलें", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Row 1: Working Days & Total Meals
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMetricBox(
                            title = "कुल कार्य दिवस",
                            value = "${summary.totalServingDays} दिन",
                            subtitle = "अवकाश: ${summary.totalHolidaysCount} दिन (अमान्य)",
                            accentColor = AmberPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetricBox(
                            title = "कुल भोजन थालियां",
                            value = "${summary.totalMealsServed}",
                            subtitle = "प्रा: ${summary.totalPrimaryMeals} | उच्च: ${summary.totalUpperPrimaryMeals}",
                            accentColor = SaffronSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 2: Total Rice Consumed & Total Cooking Cost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMetricBox(
                            title = "कुल खाद्यान्न खपत",
                            value = "${String.format(Locale.US, "%.3f", summary.totalRiceConsumedKg)} kg",
                            subtitle = "प्रा: ${String.format(Locale.US, "%.1f", summary.totalRicePrimaryKg)}k | उच्च: ${String.format(Locale.US, "%.1f", summary.totalRiceUpperPrimaryKg)}k",
                            accentColor = AccentOrange,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetricBox(
                            title = "कुल कुकिंग कॉस्ट",
                            value = "₹${String.format(Locale.US, "%.2f", summary.totalCookingCostSpent)}",
                            subtitle = "अंडा व्यय: ₹${String.format(Locale.US, "%.0f", summary.totalEggCost)}",
                            accentColor = GreenPoshan,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (summary.totalEggsDistributed > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Egg,
                                        contentDescription = "Eggs",
                                        tint = AccentOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "कुल वितरित अंडा / फल:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "${summary.totalEggsDistributed} नग (₹${String.format(Locale.US, "%.2f", summary.totalEggCost)})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3.5. Opening Balances & Receipts Card (MCR पूर्व शेष एवं प्राप्ति)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_mcr_balances_report"),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = "Balances",
                                tint = AmberPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "पूर्व माह अवशेष एवं चालू प्राप्ति",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { showBalancesDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            modifier = Modifier.testTag("btn_open_balances_dialog")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("अपडेट करें", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Balance overview rows
                    val totalPrevRice = profile.prevBalanceGrainBalvatika + profile.prevBalanceGrainPrimary + profile.prevBalanceGrainUpperPrimary
                    val totalRecRice = profile.receivedGrainBalvatika + profile.receivedGrainPrimary + profile.receivedGrainUpperPrimary
                    val totalPrevCost = profile.prevBalanceCostBalvatika + profile.prevBalanceCostPrimary + profile.prevBalanceCostUpperPrimary
                    val totalRecCost = profile.receivedCostBalvatika + profile.receivedCostPrimary + profile.receivedCostUpperPrimary

                    StockBalanceRowItem(
                        label = "🍚 चावल कुल (पूर्व शेष / चालू प्राप्ति):",
                        value = "${String.format(Locale.US, "%.1f", totalPrevRice)} kg / ${String.format(Locale.US, "%.1f", totalRecRice)} kg",
                        color = AccentOrange
                    )

                    StockBalanceRowItem(
                        label = "💰 कुकिंग कॉस्ट (पूर्व शेष / चालू प्राप्ति):",
                        value = "₹${String.format(Locale.US, "%.0f", totalPrevCost)} / ₹${String.format(Locale.US, "%.0f", totalRecCost)}",
                        color = GreenPoshan
                    )

                    StockBalanceRowItem(
                        label = "🥚 अंडा / फल (पूर्व शेष / चालू प्राप्ति):",
                        value = "₹${String.format(Locale.US, "%.0f", profile.prevBalanceEggPrimary + profile.prevBalanceEggUpperPrimary)} / ₹${String.format(Locale.US, "%.0f", profile.receivedEggPrimary + profile.receivedEggUpperPrimary)}",
                        color = SaffronSecondary
                    )

                    StockBalanceRowItem(
                        label = "🌾 रागी / मडुआ (पूर्व शेष / चालू प्राप्ति):",
                        value = "₹${String.format(Locale.US, "%.0f", profile.prevBalanceRagiPrimary + profile.prevBalanceRagiUpperPrimary)} / ₹${String.format(Locale.US, "%.0f", profile.receivedRagiPrimary + profile.receivedRagiUpperPrimary)}",
                        color = AmberPrimary
                    )
                }
            }
        }

        // 4. Monthly Rice Stock Reconciliation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "मासिक चावल स्टॉक मिलान (Stock Reconciliation)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    StockBalanceRowItem(
                        label = "प्रारंभिक शेष (Opening Stock):",
                        value = "${String.format(Locale.US, "%.3f", summary.openingRiceStockKg)} kg"
                    )
                    StockBalanceRowItem(
                        label = "(+) माह में प्राप्त चावल (Received):",
                        value = "${String.format(Locale.US, "%.3f", summary.receivedRiceStockKg)} kg"
                    )
                    StockBalanceRowItem(
                        label = "कुल उपलब्ध चावल (Total Available):",
                        value = "${String.format(Locale.US, "%.3f", summary.openingRiceStockKg + summary.receivedRiceStockKg)} kg",
                        isBold = true
                    )
                    StockBalanceRowItem(
                        label = "(-) माह में कुल खपत (Consumed):",
                        value = "${String.format(Locale.US, "%.3f", summary.totalRiceConsumedKg)} kg",
                        color = AccentOrange
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    StockBalanceRowItem(
                        label = "अंतिम शेष चावल (Closing Balance):",
                        value = "${String.format(Locale.US, "%.3f", summary.closingRiceStockKg)} kg",
                        isBold = true,
                        color = if (summary.closingRiceStockKg < 50.0) AmberPrimary else GreenPoshan
                    )
                }
            }
        }

        // 5. Day-by-Day Register Logs List Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "दिनांकवार दैनिक प्रविष्टि (${summary.dailyLogs.size} दिन)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                TextButton(onClick = { showMcrDialog = true }) {
                    Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("MCR प्रारूप")
                }
            }
        }

        if (summary.dailyLogs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No data",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${summary.monthName} $currentYear में कोई MDM रिकॉर्ड दर्ज नहीं है",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "'दैनिक गणना' टैब में जाकर इस माह की तिथियों का विवरण दर्ज करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        } else {
            items(summary.dailyLogs, key = { it.id }) { log ->
                DailyLogItemCard(
                    log = log,
                    onEditClick = { onNavigateToDate(log.date) },
                    onDeleteClick = { itemToDelete = log },
                    onToggleHolidayClick = { holidayToggleLog = log }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Modal Bottom Sheet / Dialog for MCR Text View & Copy
    if (showMcrDialog) {
        val mcrText = MdmReportFormatter.generateMcrTextReport(summary, profile)

        AlertDialog(
            onDismissRequest = { showMcrDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "मासिक विवरणी (MCR) प्रारूप",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showMcrDialog = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mcrText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                lineHeight = 14.sp
                            ),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("MDM MCR Report", mcrText)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "रिपोर्ट कॉपी हो गई!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("कॉपी करें")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "MDM MCR Report - ${profile.schoolName}")
                            putExtra(Intent.EXTRA_TEXT, mcrText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "MDM रिपोर्ट शेयर करें"))
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें")
                }
            }
        )
    }

    // Confirmation Dialog for Log Deletion
    if (itemToDelete != null) {
        val log = itemToDelete!!
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("रिकॉर्ड हटाएं?") },
            text = { Text("क्या आप दिनांक ${log.date} (${log.dayOfWeek}) का MDM रिकॉर्ड हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteLog(log)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हटाएं", color = MaterialTheme.colorScheme.onError)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // Dialog: Edit Working Days for Month
    if (showWorkingDaysDialog) {
        val calculatedDays = summary.dailyLogs.count { !it.isHoliday }
        var inputDays by remember { mutableStateOf(summary.totalServingDays.toString()) }
        AlertDialog(
            onDismissRequest = { showWorkingDaysDialog = false },
            title = {
                Text(
                    text = "कार्य दिवस संपादित करें (Set Working Days)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "माह: ${summary.monthName} $currentYear",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AmberPrimary
                    )
                    Text(
                        text = "कुल दर्ज कार्य दिवस (स्वतः गणना): $calculatedDays दिन\nदर्ज अवकाश दिवस: ${summary.totalHolidaysCount} दिन (अमान्य)\n\nयदि आप इस माह के कुल कार्य दिवसों की संख्या को किसी विशेष सरकारी आदेशानुसार मैन्युअल सेट करना चाहते हैं तो यहाँ दर्ज करें:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = inputDays,
                        onValueChange = { inputDays = it },
                        label = { Text("मासिक कार्य दिवसों की संख्या") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_custom_working_days"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                inputDays = calculatedDays.toString()
                                viewModel.setCustomWorkingDays(null)
                                Toast.makeText(context, "स्वतः गणना पुनः लागू की गई ($calculatedDays दिन)", Toast.LENGTH_SHORT).show()
                                showWorkingDaysDialog = false
                            }
                        ) {
                            Text("स्वतः गणना रीसेट करें")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = inputDays.toIntOrNull()
                        if (parsed != null && parsed >= 0) {
                            viewModel.setCustomWorkingDays(parsed)
                            Toast.makeText(context, "कार्य दिवस अपडेट हुए: $parsed दिन", Toast.LENGTH_SHORT).show()
                            showWorkingDaysDialog = false
                        } else {
                            Toast.makeText(context, "कृपया मान्य संख्या दर्ज करें", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                    modifier = Modifier.testTag("btn_confirm_working_days")
                ) {
                    Text("लागू करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWorkingDaysDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // Dialog: Edit Opening Balances & Receipts (MCR पूर्व शेष / चालू प्राप्ति)
    if (showBalancesDialog) {
        var grainBV by remember { mutableStateOf(profile.prevBalanceGrainBalvatika.toString()) }
        var grainP by remember { mutableStateOf(profile.prevBalanceGrainPrimary.toString()) }
        var grainUP by remember { mutableStateOf(profile.prevBalanceGrainUpperPrimary.toString()) }

        var recGrainBV by remember { mutableStateOf(profile.receivedGrainBalvatika.toString()) }
        var recGrainP by remember { mutableStateOf(profile.receivedGrainPrimary.toString()) }
        var recGrainUP by remember { mutableStateOf(profile.receivedGrainUpperPrimary.toString()) }

        var costBV by remember { mutableStateOf(profile.prevBalanceCostBalvatika.toString()) }
        var costP by remember { mutableStateOf(profile.prevBalanceCostPrimary.toString()) }
        var costUP by remember { mutableStateOf(profile.prevBalanceCostUpperPrimary.toString()) }

        var recCostBV by remember { mutableStateOf(profile.receivedCostBalvatika.toString()) }
        var recCostP by remember { mutableStateOf(profile.receivedCostPrimary.toString()) }
        var recCostUP by remember { mutableStateOf(profile.receivedCostUpperPrimary.toString()) }

        var eggP by remember { mutableStateOf(profile.prevBalanceEggPrimary.toString()) }
        var eggUP by remember { mutableStateOf(profile.prevBalanceEggUpperPrimary.toString()) }
        var recEggP by remember { mutableStateOf(profile.receivedEggPrimary.toString()) }
        var recEggUP by remember { mutableStateOf(profile.receivedEggUpperPrimary.toString()) }

        var ragiP by remember { mutableStateOf(profile.prevBalanceRagiPrimary.toString()) }
        var ragiUP by remember { mutableStateOf(profile.prevBalanceRagiUpperPrimary.toString()) }
        var recRagiP by remember { mutableStateOf(profile.receivedRagiPrimary.toString()) }
        var recRagiUP by remember { mutableStateOf(profile.receivedRagiUpperPrimary.toString()) }

        AlertDialog(
            onDismissRequest = { showBalancesDialog = false },
            title = {
                Text(
                    text = "पूर्व माह अवशेष व चालू प्राप्ति (MCR Balances)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. खाद्यान्न / चावल (Rice Stock in kg)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AmberPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grainP,
                            onValueChange = { grainP = it },
                            label = { Text("प्राथ. पूर्व शेष (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recGrainP,
                            onValueChange = { recGrainP = it },
                            label = { Text("प्राथ. प्राप्ति (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grainUP,
                            onValueChange = { grainUP = it },
                            label = { Text("उच्च प्राथ. पूर्व (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recGrainUP,
                            onValueChange = { recGrainUP = it },
                            label = { Text("उच्च प्राप्ति (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = grainBV,
                            onValueChange = { grainBV = it },
                            label = { Text("बाल वाटिका पूर्व (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recGrainBV,
                            onValueChange = { recGrainBV = it },
                            label = { Text("बाल वाटिका प्राप्ति (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "2. कुकिंग कॉस्ट राशि (Cooking Cost in ₹)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = GreenPoshan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costP,
                            onValueChange = { costP = it },
                            label = { Text("प्राथ. पूर्व शेष (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recCostP,
                            onValueChange = { recCostP = it },
                            label = { Text("प्राथ. प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costUP,
                            onValueChange = { costUP = it },
                            label = { Text("उच्च प्राथ. पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recCostUP,
                            onValueChange = { recCostUP = it },
                            label = { Text("उच्च प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costBV,
                            onValueChange = { costBV = it },
                            label = { Text("बाल वाटिका पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recCostBV,
                            onValueChange = { recCostBV = it },
                            label = { Text("बाल वाटिका प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "3. अंडा / मौसमी फल राशि (Egg Fund in ₹)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SaffronSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = eggP,
                            onValueChange = { eggP = it },
                            label = { Text("प्राथ. अंडा पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recEggP,
                            onValueChange = { recEggP = it },
                            label = { Text("प्राथ. अंडा प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = eggUP,
                            onValueChange = { eggUP = it },
                            label = { Text("उच्च अंडा पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recEggUP,
                            onValueChange = { recEggUP = it },
                            label = { Text("उच्च अंडा प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "4. रागी / मडुआ लड्डू राशि (Ragi Fund in ₹)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AmberPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ragiP,
                            onValueChange = { ragiP = it },
                            label = { Text("प्राथ. रागी पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recRagiP,
                            onValueChange = { recRagiP = it },
                            label = { Text("प्राथ. रागी प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ragiUP,
                            onValueChange = { ragiUP = it },
                            label = { Text("उच्च रागी पूर्व (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recRagiUP,
                            onValueChange = { recRagiUP = it },
                            label = { Text("उच्च रागी प्राप्ति (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedProfile = profile.copy(
                            prevBalanceGrainBalvatika = grainBV.toDoubleOrNull() ?: 0.0,
                            prevBalanceGrainPrimary = grainP.toDoubleOrNull() ?: 0.0,
                            prevBalanceGrainUpperPrimary = grainUP.toDoubleOrNull() ?: 0.0,
                            receivedGrainBalvatika = recGrainBV.toDoubleOrNull() ?: 0.0,
                            receivedGrainPrimary = recGrainP.toDoubleOrNull() ?: 0.0,
                            receivedGrainUpperPrimary = recGrainUP.toDoubleOrNull() ?: 0.0,
                            prevBalanceCostBalvatika = costBV.toDoubleOrNull() ?: 0.0,
                            prevBalanceCostPrimary = costP.toDoubleOrNull() ?: 0.0,
                            prevBalanceCostUpperPrimary = costUP.toDoubleOrNull() ?: 0.0,
                            receivedCostBalvatika = recCostBV.toDoubleOrNull() ?: 0.0,
                            receivedCostPrimary = recCostP.toDoubleOrNull() ?: 0.0,
                            receivedCostUpperPrimary = recCostUP.toDoubleOrNull() ?: 0.0,
                            prevBalanceEggPrimary = eggP.toDoubleOrNull() ?: 0.0,
                            prevBalanceEggUpperPrimary = eggUP.toDoubleOrNull() ?: 0.0,
                            receivedEggPrimary = recEggP.toDoubleOrNull() ?: 0.0,
                            receivedEggUpperPrimary = recEggUP.toDoubleOrNull() ?: 0.0,
                            prevBalanceRagiPrimary = ragiP.toDoubleOrNull() ?: 0.0,
                            prevBalanceRagiUpperPrimary = ragiUP.toDoubleOrNull() ?: 0.0,
                            receivedRagiPrimary = recRagiP.toDoubleOrNull() ?: 0.0,
                            receivedRagiUpperPrimary = recRagiUP.toDoubleOrNull() ?: 0.0,
                            // Keep opening Rice Stock in sync
                            initialOpeningStockKg = (grainP.toDoubleOrNull() ?: 0.0) + (grainUP.toDoubleOrNull() ?: 0.0) + (grainBV.toDoubleOrNull() ?: 0.0)
                        )
                        viewModel.updateSchoolProfile(updatedProfile)
                        Toast.makeText(context, "पूर्व शेष एवं प्राप्तियां सुरक्षित हो गईं!", Toast.LENGTH_SHORT).show()
                        showBalancesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                    modifier = Modifier.testTag("btn_save_balances_dialog")
                ) {
                    Text("सुरक्षित करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBalancesDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // Dialog: Toggle Holiday for specific date
    if (holidayToggleLog != null) {
        val log = holidayToggleLog!!
        var isHoliday by remember { mutableStateOf(log.isHoliday) }
        var reason by remember { mutableStateOf(log.holidayReason.ifBlank { if (log.dayOfWeek == "रविवार") "रविवार" else "सरकारी अवकाश" }) }

        val holidayPresets = listOf("रविवार", "सरकारी अवकाश", "स्थानीय अवकाश", "त्योहार", "मौसम/शीतकालीन अवकाश", "प्रशासनिक अवकाश")

        AlertDialog(
            onDismissRequest = { holidayToggleLog = null },
            title = {
                Text(
                    text = "दिनांक स्थिति बदलें (${log.date})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "दिनांक: ${log.date} (${log.dayOfWeek})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AmberPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !isHoliday,
                            onClick = { isHoliday = false },
                            label = { Text("🟢 कार्य दिवस") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = isHoliday,
                            onClick = { isHoliday = true },
                            label = { Text("🔴 अवकाश (Holiday)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (isHoliday) {
                        Text(
                            text = "अवकाश के दिनों का कार्य दिवस में काउंट नहीं होगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            label = { Text("अवकाश का कारण (Holiday Reason)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("शीघ्र चयन:", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            holidayPresets.forEach { preset ->
                                SuggestionChip(
                                    onClick = { reason = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.toggleHolidayForDate(log.date, isHoliday, if (isHoliday) reason else "")
                        Toast.makeText(
                            context,
                            if (isHoliday) "दिनांक ${log.date} को अवकाश चिह्नित किया गया" else "दिनांक ${log.date} को कार्य दिवस बनाया गया",
                            Toast.LENGTH_SHORT
                        ).show()
                        holidayToggleLog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                ) {
                    Text("लागू करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { holidayToggleLog = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
private fun SummaryMetricBox(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StockBalanceRowItem(
    label: String,
    value: String,
    isBold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
private fun DailyLogItemCard(
    log: MdmDailyLog,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onToggleHolidayClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header Row: Date & Action Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (log.isHoliday) MaterialTheme.colorScheme.surfaceVariant else AmberPrimary.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = log.date.split("-").lastOrNull() ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (log.isHoliday) MaterialTheme.colorScheme.onSurfaceVariant else AmberPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "${log.date} (${log.dayOfWeek})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (log.isHoliday) "🔴 ${log.holidayReason.ifBlank { "अवकाश" }}" else log.menuServed,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (log.isHoliday) Color.Red else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Holiday / Working Day Toggle Button
                    IconButton(
                        onClick = onToggleHolidayClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (log.isHoliday) Icons.Default.EventBusy else Icons.Default.Tune,
                            contentDescription = "Toggle Holiday",
                            tint = if (log.isHoliday) Color.Red else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = AmberPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (!log.isHoliday) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                // Attendance Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("उपस्थिति", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "प्रा: ${log.primaryAttendance} | उच्च: ${log.upperPrimaryAttendance} (कुल ${log.primaryAttendance + log.upperPrimaryAttendance})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("चावल खपत", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${String.format(Locale.US, "%.3f", log.totalRiceKg)} kg",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = AccentOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("कुकिंग लागत", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "₹${String.format(Locale.US, "%.2f", log.totalCookingCost)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = GreenPoshan
                        )
                    }
                    if (log.eggsDistributed > 0) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("अंडा वितरण", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${log.eggsDistributed} नग (₹${String.format(Locale.US, "%.0f", log.eggCost)})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SaffronSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
