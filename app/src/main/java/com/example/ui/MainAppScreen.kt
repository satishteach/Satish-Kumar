package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.components.MdmBottomNavigationBar
import com.example.ui.components.MdmHeaderBar
import com.example.ui.components.MdmNavTab
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyCalculatorScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.RiceStockScreen
import com.example.ui.screens.SettingsAndRulesScreen
import com.example.ui.viewmodel.MdmViewModel

@Composable
fun MainAppScreen(
    viewModel: MdmViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    var showAuthScreen by remember { mutableStateOf(false) }
    var initialAuthTab by remember { mutableIntStateOf(0) }

    var currentTab by remember { mutableStateOf(MdmNavTab.CALCULATOR) }
    val profile by viewModel.schoolProfile.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    if (!isLoggedIn || showAuthScreen) {
        AuthScreen(
            viewModel = viewModel,
            initialTab = initialAuthTab,
            onDismiss = if (isLoggedIn) {
                { showAuthScreen = false }
            } else null,
            modifier = modifier
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize().testTag("main_scaffold"),
            topBar = {
                MdmHeaderBar(
                    schoolProfile = profile,
                    onProfileClick = { currentTab = MdmNavTab.SETTINGS },
                    onAuthClick = {
                        initialAuthTab = 0
                        showAuthScreen = true
                    }
                )
            },
            bottomBar = {
                MdmBottomNavigationBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = currentTab, label = "TabTransition") { tab ->
                    when (tab) {
                        MdmNavTab.CALCULATOR -> {
                            DailyCalculatorScreen(viewModel = viewModel)
                        }
                        MdmNavTab.MONTHLY_REPORT -> {
                            MonthlyReportScreen(
                                viewModel = viewModel,
                                onNavigateToDate = { date ->
                                    viewModel.setDate(date)
                                    currentTab = MdmNavTab.CALCULATOR
                                }
                            )
                        }
                        MdmNavTab.RICE_STOCK -> {
                            RiceStockScreen(viewModel = viewModel)
                        }
                        MdmNavTab.SETTINGS -> {
                            SettingsAndRulesScreen(
                                viewModel = viewModel,
                                onOpenAuth = { tabIndex ->
                                    initialAuthTab = tabIndex
                                    showAuthScreen = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
