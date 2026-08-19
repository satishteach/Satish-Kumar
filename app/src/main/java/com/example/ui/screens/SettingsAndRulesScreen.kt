package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import com.example.R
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.WeeklyMenuItem
import com.example.ui.components.DistrictSelectorField
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GreenPoshan
import com.example.ui.theme.SaffronSecondary
import com.example.ui.viewmodel.MdmViewModel
import com.example.ui.viewmodel.SyncStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndRulesScreen(
    viewModel: MdmViewModel,
    onOpenAuth: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentProfile by viewModel.schoolProfile.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val weeklyMenu by viewModel.customWeeklyMenu.collectAsState()

    var schoolName by remember(currentProfile) { mutableStateOf(currentProfile.schoolName) }
    var udiseCode by remember(currentProfile) { mutableStateOf(currentProfile.udiseCode) }
    var district by remember(currentProfile) { mutableStateOf(currentProfile.district) }
    var block by remember(currentProfile) { mutableStateOf(currentProfile.block) }
    var cluster by remember(currentProfile) { mutableStateOf(currentProfile.cluster) }
    var panchayat by remember(currentProfile) { mutableStateOf(currentProfile.panchayat) }
    var village by remember(currentProfile) { mutableStateOf(currentProfile.village) }
    var headmasterName by remember(currentProfile) { mutableStateOf(currentProfile.headmasterName) }
    var mobileNumber by remember(currentProfile) { mutableStateOf(currentProfile.mobileNumber) }

    var enrolledBalvatikaText by remember(currentProfile) { mutableStateOf(currentProfile.enrolledBalvatika.toString()) }
    var enrolledPrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.enrolledPrimary.toString()) }
    var enrolledUpperText by remember(currentProfile) { mutableStateOf(currentProfile.enrolledUpperPrimary.toString()) }

    var rateBalvatikaText by remember(currentProfile) { mutableStateOf(currentProfile.rateBalvatika.toString()) }
    var rateCookingPrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.ratePrimary.toString()) }
    var rateCookingUpperText by remember(currentProfile) { mutableStateOf(currentProfile.rateUpperPrimary.toString()) }
    var rateRicePrimaryText by remember(currentProfile) { mutableStateOf(currentProfile.rateRicePrimaryGrams.toString()) }
    var rateRiceUpperText by remember(currentProfile) { mutableStateOf(currentProfile.rateRiceUpperPrimaryGrams.toString()) }
    var rateEggText by remember(currentProfile) { mutableStateOf(currentProfile.rateEggPerUnit.toString()) }
    var rateRagiText by remember(currentProfile) { mutableStateOf(currentProfile.rateRagiPerUnit.toString()) }

    // --- Opening Balances & Receipts States (पूर्व माह अवशेष एवं प्राप्ति) ---
    var prevGrainBVText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceGrainBalvatika.toString()) }
    var prevGrainPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceGrainPrimary.toString()) }
    var prevGrainUPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceGrainUpperPrimary.toString()) }
    var recGrainBVText by remember(currentProfile) { mutableStateOf(currentProfile.receivedGrainBalvatika.toString()) }
    var recGrainPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedGrainPrimary.toString()) }
    var recGrainUPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedGrainUpperPrimary.toString()) }

    var prevCostBVText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceCostBalvatika.toString()) }
    var prevCostPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceCostPrimary.toString()) }
    var prevCostUPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceCostUpperPrimary.toString()) }
    var recCostBVText by remember(currentProfile) { mutableStateOf(currentProfile.receivedCostBalvatika.toString()) }
    var recCostPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedCostPrimary.toString()) }
    var recCostUPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedCostUpperPrimary.toString()) }

    var prevEggPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceEggPrimary.toString()) }
    var prevEggUPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceEggUpperPrimary.toString()) }
    var recEggPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedEggPrimary.toString()) }
    var recEggUPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedEggUpperPrimary.toString()) }

    var prevRagiPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceRagiPrimary.toString()) }
    var prevRagiUPText by remember(currentProfile) { mutableStateOf(currentProfile.prevBalanceRagiUpperPrimary.toString()) }
    var recRagiPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedRagiPrimary.toString()) }
    var recRagiUPText by remember(currentProfile) { mutableStateOf(currentProfile.receivedRagiUpperPrimary.toString()) }

    var isBalanceSectionExpanded by remember { mutableStateOf(true) }

    // Cook input state
    var newCookNameInput by remember { mutableStateOf("") }

    // Collapsible Menu section
    var isMenuSectionExpanded by remember { mutableStateOf(true) }

    // Sync & Backup states
    val syncStatus by viewModel.syncStatus.collectAsState()
    val lastSyncTime by viewModel.lastSyncTime.collectAsState()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsState()
    var showRestoreDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 0. User Account & Login / Signup Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("card_user_account"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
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
                                    .size(38.dp)
                                    .border(1.dp, GreenPoshan.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_logo_jharkhand),
                                    contentDescription = "Jharkhand Government Logo",
                                    modifier = Modifier.size(38.dp).padding(2.dp)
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

                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = currentUser?.teacherName ?: currentProfile.headmasterName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "U-DISE: ${currentUser?.udiseCode ?: currentProfile.udiseCode} (${currentProfile.schoolName})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Action Buttons Row: Login, Sign Up, Logout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenAuth(0) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                        modifier = Modifier.weight(1f).testTag("btn_goto_login")
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Login", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("लॉग इन", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }

                    OutlinedButton(
                        onClick = { onOpenAuth(1) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f).testTag("btn_goto_signup")
                    ) {
                        Icon(Icons.Default.School, contentDescription = "Sign Up", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("साइन अप (नया खाता)", fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp)
                    }

                    OutlinedButton(
                        onClick = { viewModel.logout() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_logout")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // 0.5. Data Backup & Sync Card (नया डेटा सुरक्षा व सिंक फीचर)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_backup_sync"),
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GreenPoshan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (syncStatus) {
                                    SyncStatus.SYNCING -> Icons.Default.CloudSync
                                    SyncStatus.SYNCED -> Icons.Default.CloudDone
                                    else -> Icons.Default.Sync
                                },
                                contentDescription = "Sync Status",
                                tint = GreenPoshan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "डेटा सुरक्षा, बैकअप एवं सिंक",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val syncDateStr = remember(lastSyncTime) {
                                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(lastSyncTime))
                            }
                            Text(
                                text = if (syncStatus == SyncStatus.SYNCING) "🔄 डेटा सिंक हो रहा है..." else "🟢 सुरक्षित • अंतिम सिंक: $syncDateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (syncStatus == SyncStatus.SYNCING) AmberPrimary else GreenPoshan,
                                fontSize = 9.5.sp
                            )
                        }
                    }

                    // Quick Sync Button
                    IconButton(
                        onClick = { viewModel.performManualSync() },
                        modifier = Modifier.testTag("btn_quick_sync")
                    ) {
                        if (syncStatus == SyncStatus.SYNCING) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AmberPrimary)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync Now",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Auto Backup Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "दैनिक ऑटो सिंक (Auto Backup on Save)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "दैनिक डेटा सेव होते ही स्वतः रूम डेटाबेस में सुरक्षित व सिंक होगा",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 9.5.sp
                        )
                    }
                    Switch(
                        checked = autoBackupEnabled,
                        onCheckedChange = { viewModel.toggleAutoBackup(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = GreenPoshan
                        )
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Export Full Backup JSON button
                Button(
                    onClick = { viewModel.exportFullBackup(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_export_backup"),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPoshan),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("सम्पूर्ण डेटा बैकअप डाउनलोड / शेयर करें (.JSON)", fontWeight = FontWeight.Bold)
                }

                // Row for CSV Export & Restore Backup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Export CSV Button
                    OutlinedButton(
                        onClick = { viewModel.exportCsvReport(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_export_csv"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("एक्सेल / CSV", fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp)
                    }

                    // Restore Button
                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_restore_backup"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("बैकअप रिस्टोर", fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp)
                    }
                }
            }
        }

        // 1. School Information Card (with FIXED District Selector)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "School",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "विद्यालय विवरण (School Profile)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("विद्यालय का नाम (School Name)") },
                    modifier = Modifier.fillMaxWidth().testTag("input_school_name"),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = udiseCode,
                        onValueChange = { udiseCode = it },
                        label = { Text("U-DISE कोड") },
                        modifier = Modifier.weight(1f).testTag("input_udise"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // 100% Reliable District Selector Dropdown/Dialog
                    DistrictSelectorField(
                        selectedDistrict = district,
                        onDistrictSelected = { district = it },
                        modifier = Modifier.weight(1f)
                    )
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
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = cluster,
                        onValueChange = { cluster = it },
                        label = { Text("संकुल (Cluster)") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = panchayat,
                        onValueChange = { panchayat = it },
                        label = { Text("पंचायत") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        label = { Text("गाँव") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = headmasterName,
                        onValueChange = { headmasterName = it },
                        label = { Text("प्रधानाध्यापक नाम") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = { Text("मोबाइल") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // 2. Cooks / Rasoiya Management Card (Add, Remove, View)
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "Cooks",
                            tint = AmberPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "रसोइया-सह-सहायिका प्रबंधन (${currentProfile.cookList.size} रसोइया)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "विद्यालय में कार्यरत रसोइया का नाम जोड़ें या हटाएं:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // List of current cooks
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentProfile.cookList.forEachIndexed { index, cookName ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(AmberPrimary.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            fontWeight = FontWeight.Bold,
                                            color = AmberPrimary,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cookName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.removeCook(cookName)
                                    },
                                    modifier = Modifier.size(32.dp).testTag("btn_remove_cook_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Cook",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Add New Cook Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newCookNameInput,
                        onValueChange = { newCookNameInput = it },
                        label = { Text("नया रसोइया का नाम") },
                        placeholder = { Text("उदा. KANTI DEVI / कांति देवी") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_new_cook_name"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (newCookNameInput.isNotBlank()) {
                                viewModel.addCook(newCookNameInput.trim())
                                newCookNameInput = ""
                            }
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("btn_add_cook"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("जोड़ें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Weekly MDM Menu Editor Card (Monday to Saturday)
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isMenuSectionExpanded = !isMenuSectionExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "Menu",
                            tint = AccentOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "साप्ताहिक MDM मेनू कस्टमाइज़ / एडिट करें",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = { isMenuSectionExpanded = !isMenuSectionExpanded }) {
                        Icon(
                            imageVector = if (isMenuSectionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle Menu"
                        )
                    }
                }

                AnimatedVisibility(visible = isMenuSectionExpanded) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "प्रत्येक दिन का मेनू एवं अंडा/फल वितरण दिवस अपनी सुविधानुसार बदलें:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val dayOrder = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")

                        dayOrder.forEach { dayKey ->
                            val item = weeklyMenu[dayKey]
                            if (item != null) {
                                WeeklyMenuItemEditor(
                                    dayKey = dayKey,
                                    item = item,
                                    onSave = { updatedTitle, hasEgg, ingredients ->
                                        viewModel.updateWeeklyMenuItem(
                                            dayKey = dayKey,
                                            menuTitleHindi = updatedTitle,
                                            hasEggOrFruit = hasEgg,
                                            ingredients = ingredients
                                        )
                                    }
                                )
                            }
                        }

                        // Reset Menu Button
                        OutlinedButton(
                            onClick = {
                                viewModel.resetWeeklyMenuToDefault()
                                Toast.makeText(context, "मेनू डिफ़ॉल्ट पर रीसेट हुआ!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("सरकारी डिफ़ॉल्ट मेनू पर रीसेट करें")
                        }
                    }
                }
            }
        }

        // 4. Student Enrollment Card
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
                Text(
                    text = "नामांकित छात्र संख्या (Enrolled Students)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = enrolledBalvatikaText,
                        onValueChange = { enrolledBalvatikaText = it },
                        label = { Text("बाल वाटिका") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = enrolledPrimaryText,
                        onValueChange = { enrolledPrimaryText = it },
                        label = { Text("प्राथमिक (1-5)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = enrolledUpperText,
                        onValueChange = { enrolledUpperText = it },
                        label = { Text("उच्च प्रा० (6-8)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // 5. Official Norms & Rates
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Rates",
                        tint = GreenPoshan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "शासकीय दरें (Official Norms & Rates)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rateBalvatikaText,
                        onValueChange = { rateBalvatikaText = it },
                        label = { Text("बाल वाटिका (₹)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = rateCookingPrimaryText,
                        onValueChange = { rateCookingPrimaryText = it },
                        label = { Text("कुकिंग 1-5 (₹)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = rateCookingUpperText,
                        onValueChange = { rateCookingUpperText = it },
                        label = { Text("कुकिंग 6-8 (₹)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = rateEggText,
                        onValueChange = { rateEggText = it },
                        label = { Text("अंडा / फल दर (₹)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = rateRagiText,
                        onValueChange = { rateRagiText = it },
                        label = { Text("रागी दर (₹)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        // 6. Opening Balances & Receipts (पूर्व माह अवशेष एवं चालू माह प्राप्ति)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_opening_balances"),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isBalanceSectionExpanded = !isBalanceSectionExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = "Balances",
                            tint = AmberPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "पूर्व माह अवशेष व प्राप्ति (MCR Balances)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "चावल (kg), कुकिंग लागत, अंडा/फल एवं रागी राशि",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = { isBalanceSectionExpanded = !isBalanceSectionExpanded }) {
                        Icon(
                            imageVector = if (isBalanceSectionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle Balances"
                        )
                    }
                }

                AnimatedVisibility(visible = isBalanceSectionExpanded) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Section A: Foodgrain Rice (कि०ग्रा० में)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AccentOrange.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AccentOrange.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "🍚 खाद्यान्न / चावल (कि०ग्रा० में)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentOrange
                                )

                                Text("बाल वाटिका (100g):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevGrainBVText,
                                        onValueChange = { prevGrainBVText = it },
                                        label = { Text("पूर्व अवशेष kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recGrainBVText,
                                        onValueChange = { recGrainBVText = it },
                                        label = { Text("चालू प्राप्ति kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 1 से 5 (100g):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevGrainPText,
                                        onValueChange = { prevGrainPText = it },
                                        label = { Text("पूर्व अवशेष kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recGrainPText,
                                        onValueChange = { recGrainPText = it },
                                        label = { Text("चालू प्राप्ति kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 6 से 8 (150g):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevGrainUPText,
                                        onValueChange = { prevGrainUPText = it },
                                        label = { Text("पूर्व अवशेष kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recGrainUPText,
                                        onValueChange = { recGrainUPText = it },
                                        label = { Text("चालू प्राप्ति kg") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }

                        // Section B: Cooking Cost (रू० में)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GreenPoshan.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GreenPoshan.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "💰 कुकिंग कॉस्ट राशि (रू० में)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GreenPoshan
                                )

                                Text("बाल वाटिका (₹6.78):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevCostBVText,
                                        onValueChange = { prevCostBVText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recCostBVText,
                                        onValueChange = { recCostBVText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 1 से 5 (₹6.78):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevCostPText,
                                        onValueChange = { prevCostPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recCostPText,
                                        onValueChange = { recCostPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 6 से 8 (₹10.17):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevCostUPText,
                                        onValueChange = { prevCostUPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recCostUPText,
                                        onValueChange = { recCostUPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }

                        // Section C: Eggs & Fruit Funds (रू० में)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronSecondary.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SaffronSecondary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "🥚 अंडा / फल राशि (रू० में)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronSecondary
                                )

                                Text("कक्षा 1 से 5 (₹6.00):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevEggPText,
                                        onValueChange = { prevEggPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recEggPText,
                                        onValueChange = { recEggPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 6 से 8 (₹6.00):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevEggUPText,
                                        onValueChange = { prevEggUPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recEggUPText,
                                        onValueChange = { recEggUPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }

                        // Section D: Ragi / Madua Funds (रू० में)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AmberPrimary.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "🌾 रागी / मडुआ राशि (रू० में)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberPrimary
                                )

                                Text("कक्षा 1 से 5 (₹4.15):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevRagiPText,
                                        onValueChange = { prevRagiPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recRagiPText,
                                        onValueChange = { recRagiPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }

                                Text("कक्षा 6 से 8 (₹4.15):", style = MaterialTheme.typography.labelMedium)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = prevRagiUPText,
                                        onValueChange = { prevRagiUPText = it },
                                        label = { Text("पूर्व अवशेष ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = recRagiUPText,
                                        onValueChange = { recRagiUPText = it },
                                        label = { Text("चालू प्राप्ति ₹") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Save All Settings Button
        Button(
            onClick = {
                val updated = currentProfile.copy(
                    schoolName = schoolName.trim(),
                    udiseCode = udiseCode.trim(),
                    district = district.trim(),
                    block = block.trim(),
                    cluster = cluster.trim(),
                    sankulName = cluster.trim(),
                    panchayat = panchayat.trim(),
                    village = village.trim(),
                    headmasterName = headmasterName.trim(),
                    mobileNumber = mobileNumber.trim(),
                    enrolledBalvatika = enrolledBalvatikaText.toIntOrNull() ?: 0,
                    enrolledPrimary = enrolledPrimaryText.toIntOrNull() ?: 121,
                    enrolledUpperPrimary = enrolledUpperText.toIntOrNull() ?: 250,
                    rateBalvatika = rateBalvatikaText.toDoubleOrNull() ?: 6.78,
                    ratePrimary = rateCookingPrimaryText.toDoubleOrNull() ?: 6.78,
                    rateUpperPrimary = rateCookingUpperText.toDoubleOrNull() ?: 10.17,
                    rateEggPerUnit = rateEggText.toDoubleOrNull() ?: 6.00,
                    rateRagiPerUnit = rateRagiText.toDoubleOrNull() ?: 4.15,

                    // Balances and receipts
                    prevBalanceGrainBalvatika = prevGrainBVText.toDoubleOrNull() ?: 0.0,
                    prevBalanceGrainPrimary = prevGrainPText.toDoubleOrNull() ?: 0.0,
                    prevBalanceGrainUpperPrimary = prevGrainUPText.toDoubleOrNull() ?: 0.0,
                    receivedGrainBalvatika = recGrainBVText.toDoubleOrNull() ?: 0.0,
                    receivedGrainPrimary = recGrainPText.toDoubleOrNull() ?: 0.0,
                    receivedGrainUpperPrimary = recGrainUPText.toDoubleOrNull() ?: 0.0,

                    prevBalanceCostBalvatika = prevCostBVText.toDoubleOrNull() ?: 0.0,
                    prevBalanceCostPrimary = prevCostPText.toDoubleOrNull() ?: 0.0,
                    prevBalanceCostUpperPrimary = prevCostUPText.toDoubleOrNull() ?: 0.0,
                    receivedCostBalvatika = recCostBVText.toDoubleOrNull() ?: 0.0,
                    receivedCostPrimary = recCostPText.toDoubleOrNull() ?: 0.0,
                    receivedCostUpperPrimary = recCostUPText.toDoubleOrNull() ?: 0.0,

                    prevBalanceEggPrimary = prevEggPText.toDoubleOrNull() ?: 0.0,
                    prevBalanceEggUpperPrimary = prevEggUPText.toDoubleOrNull() ?: 0.0,
                    receivedEggPrimary = recEggPText.toDoubleOrNull() ?: 0.0,
                    receivedEggUpperPrimary = recEggUPText.toDoubleOrNull() ?: 0.0,

                    prevBalanceRagiPrimary = prevRagiPText.toDoubleOrNull() ?: 0.0,
                    prevBalanceRagiUpperPrimary = prevRagiUPText.toDoubleOrNull() ?: 0.0,
                    receivedRagiPrimary = recRagiPText.toDoubleOrNull() ?: 0.0,
                    receivedRagiUpperPrimary = recRagiUPText.toDoubleOrNull() ?: 0.0
                )
                viewModel.updateSchoolProfile(updated)
                Toast.makeText(context, "विवरण एवं पूर्व शेष सुरक्षित हुआ!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_save_settings"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary)
        ) {
            Icon(Icons.Default.Save, contentDescription = "Save")
            Spacer(modifier = Modifier.width(8.dp))
            Text("समस्त सेटिंग्स एवं पूर्व शेष सुरक्षित करें", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Restore Backup Dialog
    if (showRestoreDialog) {
        RestoreBackupDialog(
            onDismiss = { showRestoreDialog = false },
            onRestore = { jsonStr ->
                viewModel.restoreFromBackupJson(jsonStr) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    if (success) {
                        showRestoreDialog = false
                    }
                }
            }
        )
    }
}

@Composable
private fun RestoreBackupDialog(
    onDismiss: () -> Unit,
    onRestore: (String) -> Unit
) {
    var jsonText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudDownload,
                    contentDescription = null,
                    tint = AmberPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("डेटा बैकअप रिस्टोर करें", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "अपने पूर्व में बैकअप लिए गए .json फ़ाइल की सामग्री (JSON Data) को नीचे पेस्ट करें:",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = jsonText,
                    onValueChange = {
                        jsonText = it
                        errorMsg = null
                    },
                    label = { Text("बैकअप JSON डेटा यहाँ पेस्ट करें") },
                    placeholder = { Text("{\"version\":1, \"profile\": ...}") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("input_restore_json"),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 6
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "⚠️ ध्यान दें: बैकअप रिस्टोर करने पर पूर्व का समस्त डेटा अद्यतन/प्रतिस्थापित हो जाएगा।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.5.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (jsonText.isBlank()) {
                        errorMsg = "कृपया बैकअप JSON डेटा दर्ज करें।"
                    } else {
                        onRestore(jsonText.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPoshan),
                modifier = Modifier.testTag("btn_confirm_restore")
            ) {
                Text("रिस्टोर करें")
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
private fun WeeklyMenuItemEditor(
    dayKey: String,
    item: WeeklyMenuItem,
    onSave: (String, Boolean, String) -> Unit
) {
    var menuTitle by remember(item) { mutableStateOf(item.menuTitleHindi) }
    var hasEgg by remember(item) { mutableStateOf(item.hasEggOrFruit) }
    var ingredients by remember(item) { mutableStateOf(item.ingredients) }
    var isDirty by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(AmberPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.dayHindi.take(1),
                            fontWeight = FontWeight.Bold,
                            color = AmberPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.dayHindi} (${item.dayOfWeek})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Egg,
                        contentDescription = "Egg/Fruit",
                        tint = if (hasEgg) AccentOrange else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasEgg) "अंडा/फल दिन" else "सामान्य",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasEgg) AccentOrange else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = hasEgg,
                        onCheckedChange = {
                            hasEgg = it
                            isDirty = true
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentOrange
                        )
                    )
                }
            }

            OutlinedTextField(
                value = menuTitle,
                onValueChange = {
                    menuTitle = it
                    isDirty = true
                },
                label = { Text("मेनू (भोजन विवरण)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = false,
                maxLines = 2
            )

            if (isDirty) {
                Button(
                    onClick = {
                        onSave(menuTitle, hasEgg, ingredients)
                        isDirty = false
                    },
                    modifier = Modifier.align(Alignment.End),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPoshan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("सेव करें", fontSize = 12.sp)
                }
            }
        }
    }
}
