package com.lawfirm.manager

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lawfirm.manager.ui.navigation.JudicialTransitions
import com.lawfirm.manager.ui.navigation.Screen
import com.lawfirm.manager.ui.screens.*
import com.lawfirm.manager.ui.theme.GoldAccent
import com.lawfirm.manager.ui.theme.LawFirmTheme
import com.lawfirm.manager.ui.theme.NavyDark
import com.lawfirm.manager.utils.BiometricAuthHelper
import com.lawfirm.manager.viewmodel.LawFirmViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: LawFirmViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            var isUnlocked by remember { mutableStateOf(false) }

            val notificationPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {}

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            LaunchedEffect(settings.biometricLockEnabled) {
                if (!settings.biometricLockEnabled) {
                    isUnlocked = true
                } else if (!isUnlocked && BiometricAuthHelper.canAuthenticate(this@MainActivity)) {
                    BiometricAuthHelper.authenticate(
                        activity = this@MainActivity,
                        onSuccess = { isUnlocked = true },
                        onError = {}
                    )
                } else {
                    isUnlocked = true
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LawFirmTheme(darkTheme = settings.darkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (!isUnlocked && settings.biometricLockEnabled) {
                            BiometricLockGate(
                                onRetry = {
                                    BiometricAuthHelper.authenticate(
                                        activity = this@MainActivity,
                                        onSuccess = { isUnlocked = true },
                                        onError = {}
                                    )
                                }
                            )
                        } else {
                            LawFirmNavGraph(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BiometricLockGate(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Fingerprint,
            contentDescription = null,
            tint = GoldAccent,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("ملفات المكتب محمية بالبصمة", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
        ) {
            Text("فتح القفل بالبصمة", color = NavyDark, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LawFirmNavGraph(viewModel: LawFirmViewModel) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsState()
    val cases by viewModel.allCases.collectAsState()
    val filteredCases by viewModel.filteredCases.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedType by viewModel.selectedTypeFilter.collectAsState()
    val upcomingSessions by viewModel.upcomingSessions.collectAsState()
    val allPayments by viewModel.allPayments.collectAsState()

    val transitionStyle = settings.transitionStyle

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { JudicialTransitions.enterTransition(transitionStyle) },
        exitTransition = { JudicialTransitions.exitTransition(transitionStyle) },
        popEnterTransition = { JudicialTransitions.popEnterTransition(transitionStyle) },
        popExitTransition = { JudicialTransitions.popExitTransition(transitionStyle) }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                officeName = settings.officeName,
                onSplashFinished = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                settings = settings,
                cases = cases,
                upcomingSessions = upcomingSessions,
                payments = allPayments,
                onNavigateToCases = { navController.navigate(Screen.CasesList.route) },
                onNavigateToAddCase = { navController.navigate(Screen.AddEditCase.createRoute(0L)) },
                onNavigateToCaseDetails = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) },
                onNavigateToCalculator = { navController.navigate(Screen.DeadlineCalculator.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.CasesList.route) {
            CasesListScreen(
                cases = filteredCases,
                searchQuery = searchQuery,
                selectedType = selectedType,
                onSearchChange = viewModel::updateSearchQuery,
                onTypeSelected = viewModel::updateTypeFilter,
                onBack = { navController.popBackStack() },
                onAddCase = { navController.navigate(Screen.AddEditCase.createRoute(0L)) },
                onSelectCase = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) }
            )
        }

        composable(
            route = Screen.AddEditCase.route,
            arguments = listOf(navArgument("caseId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
            val existingCase by viewModel.getCaseById(caseId).collectAsState(initial = null)
            AddEditCaseScreen(
                existingCase = existingCase,
                currencySymbol = settings.currencySymbol,
                onSave = { savedCase ->
                    viewModel.saveCase(savedCase) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CaseDetails.route,
            arguments = listOf(navArgument("caseId") { type = NavType.LongType })
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
            val legalCase by viewModel.getCaseById(caseId).collectAsState(initial = null)
            val sessions by viewModel.getSessionsForCase(caseId).collectAsState(initial = emptyList())
            val payments by viewModel.getPaymentsForCase(caseId).collectAsState(initial = emptyList())
            val documents by viewModel.getDocumentsForCase(caseId).collectAsState(initial = emptyList())

            CaseDetailsScreen(
                legalCase = legalCase,
                sessions = sessions,
                payments = payments,
                documents = documents,
                settings = settings,
                onBack = { navController.popBackStack() },
                onEditCase = { id -> navController.navigate(Screen.AddEditCase.createRoute(id)) },
                onSaveSession = viewModel::addOrUpdateSession,
                onDeleteSession = viewModel::deleteSession,
                onAddPayment = viewModel::addPayment,
                onDeletePayment = viewModel::deletePayment,
                onAddDocument = viewModel::addDocument,
                onDeleteDocument = viewModel::deleteDocument
            )
        }

        composable(Screen.DeadlineCalculator.route) {
            DeadlineCalculatorScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                settings = settings,
                onSaveProfile = viewModel::updateOfficeProfile,
                onToggleDarkMode = viewModel::setDarkMode,
                onToggleBiometric = viewModel::setBiometricLock,
                onUpdateAlarmPrefs = viewModel::updateAlarmSettings,
                onChangeTransitionStyle = viewModel::setTransitionStyle,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
