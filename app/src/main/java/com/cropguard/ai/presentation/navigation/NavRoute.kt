package com.cropguard.ai.presentation.navigation

/**
 * All navigation routes for the CropGuard AI application.
 */
sealed class NavRoute(val route: String) {
    // Auth & Startup
    object Splash : NavRoute("splash")
    object Onboarding : NavRoute("onboarding")
    object Login : NavRoute("login")
    object Register : NavRoute("register")
    object ForgotPassword : NavRoute("forgot_password")
    
    // Main Dashboard & Profile
    object Home : NavRoute("home")
    object Profile : NavRoute("profile")
    object EditProfile : NavRoute("edit_profile")
    
    // Scanning Flow
    object Scanner : NavRoute("scanner")
    object Analysing : NavRoute("analysing/{imageUri}") {
        fun createRoute(imageUri: String) = "analysing/$imageUri"
    }
    object Result : NavRoute("result/{detectionId}") {
        fun createRoute(detectionId: Int) = "result/$detectionId"
    }
    object LowConfidence : NavRoute("low_confidence/{confidence}/{imagePath}") {
        fun createRoute(confidence: Float, imagePath: String) =
            "low_confidence/$confidence/${android.net.Uri.encode(imagePath)}"
    }
    object BatchAnalysing : NavRoute("batch_analysing/{imagePaths}") {
        fun createRoute(imagePaths: List<String>) =
            "batch_analysing/${android.net.Uri.encode(imagePaths.joinToString("|"))}"
    }
    object BatchResult : NavRoute("batch_result/{detectionIds}") {
        fun createRoute(detectionIds: List<Int>) =
            "batch_result/${detectionIds.joinToString(",")}"
    }
    
    // History & Information
    object History : NavRoute("history")
    object HistoryDetail : NavRoute("history_detail/{detectionId}") {
        fun createRoute(id: Int) = "history_detail/$id"
    }
    object DiseaseLibrary : NavRoute("disease_library")
    object Settings : NavRoute("settings")
    
    // Advanced Community Features
    object Community : NavRoute("community")
    object OutbreakMap : NavRoute("outbreak_map")
    object TreatmentTracker : NavRoute("treatment_tracker")
    object Achievements : NavRoute("achievements")
    object PrivacyPolicy : NavRoute("privacy_policy")
    object TermsOfService : NavRoute("terms_of_service")
}
