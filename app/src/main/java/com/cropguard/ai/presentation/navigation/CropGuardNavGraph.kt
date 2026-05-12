package com.cropguard.ai.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cropguard.ai.presentation.components.BottomNavBar
import com.cropguard.ai.presentation.screens.analysing.AnalysingScreen
import com.cropguard.ai.presentation.screens.community.CommunityScreen
import com.cropguard.ai.presentation.screens.history.HistoryScreen
import com.cropguard.ai.presentation.screens.home.HomeScreen
import com.cropguard.ai.presentation.screens.library.DiseaseLibraryScreen
import com.cropguard.ai.presentation.screens.login.LoginScreen
import com.cropguard.ai.presentation.screens.onboarding.OnboardingScreen
import com.cropguard.ai.presentation.screens.outbreakmap.OutbreakMapScreen
import com.cropguard.ai.presentation.screens.profile.ProfileScreen
import com.cropguard.ai.presentation.screens.legal.PrivacyPolicyScreen
import com.cropguard.ai.presentation.screens.legal.TermsOfServiceScreen
import com.cropguard.ai.presentation.screens.register.RegisterScreen
import com.cropguard.ai.presentation.screens.result.LowConfidenceScreen
import com.cropguard.ai.presentation.screens.result.ResultScreen
import com.cropguard.ai.presentation.screens.scanner.ScannerScreen
import com.cropguard.ai.presentation.screens.settings.SettingsScreen
import com.cropguard.ai.presentation.screens.settings.SettingsViewModel
import com.cropguard.ai.presentation.screens.splash.SplashScreen
import com.cropguard.ai.presentation.screens.treatmenttracker.TreatmentTrackerScreen

@Composable
fun CropGuardNavGraph(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        NavRoute.Home.route,
        NavRoute.History.route,
        NavRoute.Profile.route,
        NavRoute.Settings.route
    )

    Scaffold(
        bottomBar = { if (showBottomBar) BottomNavBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            // Auth & Startup
            composable(NavRoute.Splash.route) {
                SplashScreen(
                    onNavigateToOnboarding = {
                        navController.navigate(NavRoute.Onboarding.route) {
                            popUpTo(NavRoute.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(NavRoute.Home.route) {
                            popUpTo(NavRoute.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoute.Onboarding.route) {
                OnboardingScreen(
                    onNavigateToHome = {
                        navController.navigate(NavRoute.Login.route) {
                            popUpTo(NavRoute.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoute.Login.route) {
                LoginScreen(navController = navController)
            }

            composable(NavRoute.Register.route) {
                RegisterScreen(navController = navController)
            }

            // Dashboard & Profile
            composable(NavRoute.Home.route) {
                HomeScreen(
                    onNavigateToScanner = { navController.navigate(NavRoute.Scanner.route) },
                    onNavigateToGallery = { navController.navigate(NavRoute.Scanner.route) },
                    onNavigateToHistory = { navController.navigate(NavRoute.History.route) },
                    onNavigateToAchievements = { navController.navigate(NavRoute.Achievements.route) },
                    onNavigateToResult = { id -> navController.navigate(NavRoute.Result.createRoute(id)) },
                    onNavigateToCommunity = { navController.navigate(NavRoute.Community.route) },
                    onNavigateToMap = { navController.navigate(NavRoute.OutbreakMap.route) }
                )
            }

            composable(NavRoute.Profile.route) {
                ProfileScreen(navController = navController)
            }

            // Scanner Flow
            composable(NavRoute.Scanner.route) {
                ScannerScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onImageCaptured = { path ->
                        navController.navigate(NavRoute.Analysing.createRoute(android.net.Uri.encode(path)))
                    }
                )
            }

            composable(
                route = NavRoute.Analysing.route,
                arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
            ) { backStackEntry ->
                val path = backStackEntry.arguments?.getString("imageUri") ?: ""
                AnalysingScreen(
                    imagePath = path,
                    onNavigateToResult = { id ->
                        navController.navigate(NavRoute.Result.createRoute(id)) {
                            popUpTo(NavRoute.Scanner.route) { inclusive = true }
                        }
                    },
                    onNavigateToLowConfidence = { confidence, imagePath ->
                        navController.navigate(NavRoute.LowConfidence.createRoute(confidence, imagePath)) {
                            popUpTo(NavRoute.Scanner.route) { inclusive = true }
                        }
                    },
                    onNavigateError = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoute.Result.route,
                arguments = listOf(navArgument("detectionId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("detectionId") ?: 0
                ResultScreen(
                    detectionId = id,
                    onBack = { navController.popBackStack() },
                    onScanAgain = { navController.navigate(NavRoute.Scanner.route) }
                )
            }

            composable(
                route = NavRoute.LowConfidence.route,
                arguments = listOf(
                    navArgument("confidence") { type = NavType.FloatType },
                    navArgument("imagePath") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val confidence = backStackEntry.arguments?.getFloat("confidence") ?: 0f
                val path = backStackEntry.arguments?.getString("imagePath") ?: ""
                LowConfidenceScreen(
                    confidence = confidence,
                    imagePath = path,
                    onBack = { navController.popBackStack() },
                    onTryAgain = { navController.navigate(NavRoute.Scanner.route) },
                    onOpenGallery = { navController.navigate(NavRoute.Scanner.route) }
                )
            }

            composable(
                route = NavRoute.BatchAnalysing.route,
                arguments = listOf(navArgument("imagePaths") { type = NavType.StringType })
            ) { backStackEntry ->
                val pathsStr = backStackEntry.arguments?.getString("imagePaths") ?: ""
                val paths = pathsStr.split("|")
                com.cropguard.ai.presentation.screens.analysing.BatchAnalysingScreen(
                    imagePaths = paths,
                    onNavigateToResult = { ids ->
                        navController.navigate(NavRoute.BatchResult.createRoute(ids)) {
                            popUpTo(NavRoute.Scanner.route) { inclusive = true }
                        }
                    },
                    onNavigateError = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoute.BatchResult.route,
                arguments = listOf(navArgument("detectionIds") { type = NavType.StringType })
            ) { backStackEntry ->
                val idsStr = backStackEntry.arguments?.getString("detectionIds") ?: ""
                val ids = idsStr.split(",").mapNotNull { it.toIntOrNull() }
                com.cropguard.ai.presentation.screens.result.BatchResultScreen(
                    detectionIds = ids,
                    onBack = { navController.popBackStack() },
                    onScanAgain = { navController.navigate(NavRoute.Scanner.route) }
                )
            }

            // History & Info
            composable(NavRoute.History.route) {
                HistoryScreen(
                    onNavigateToResult = { id -> navController.navigate(NavRoute.Result.createRoute(id)) },
                    onNavigateToScanner = { navController.navigate(NavRoute.Scanner.route) }
                )
            }

            composable(NavRoute.DiseaseLibrary.route) {
                DiseaseLibraryScreen(navController = navController)
            }

            composable(NavRoute.Settings.route) {
                SettingsScreen(navController = navController)
            }

            // Advanced Features
            composable(NavRoute.Community.route) {
                CommunityScreen(navController = navController)
            }

            composable(NavRoute.OutbreakMap.route) {
                OutbreakMapScreen(navController = navController)
            }

            composable(NavRoute.TreatmentTracker.route) {
                com.cropguard.ai.presentation.screens.treatment.TreatmentTrackerScreen(onBack = { navController.popBackStack() })
            }

            composable(NavRoute.Achievements.route) {
                com.cropguard.ai.presentation.screens.achievements.AchievementScreen(navController = navController)
            }

            composable(NavRoute.PrivacyPolicy.route) {
                PrivacyPolicyScreen(navController = navController)
            }

            composable(NavRoute.TermsOfService.route) {
                TermsOfServiceScreen(navController = navController)
            }
        }
    }
}
