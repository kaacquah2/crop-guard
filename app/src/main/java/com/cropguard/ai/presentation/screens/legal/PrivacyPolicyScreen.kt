package com.cropguard.ai.presentation.screens.legal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.theme.CropGuardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.legal_privacy_policy_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CropGuardColors.Surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Last Updated: May 8, 2026",
                style = MaterialTheme.typography.labelSmall,
                color = CropGuardColors.Muted,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LegalSection(
                title = "1. Information We Collect",
                content = "CropGuard AI collects minimal data to provide our services. This includes:\n\n• Email address (via Firebase Auth) for account creation and synchronization.\n• Crash logs (via Crashlytics) to help us improve app stability.\n• FCM tokens for sending notifications about crop health and app updates."
            )

            LegalSection(
                title = "2. Device-Side Processing",
                content = "Most importantly, your crop scan images are processed entirely on your device using our offline AI model. These images are not uploaded to our servers unless you explicitly choose to share them with the community or for expert review."
            )

            LegalSection(
                title = "3. Data Usage",
                content = "We use your data to:\n\n• Authenticate your account.\n• Provide personalized crop health history.\n• Improve the AI model's accuracy through anonymous performance metrics.\n• Send relevant notifications."
            )

            LegalSection(
                title = "4. Your Rights",
                content = "You can request the deletion of your account and associated data at any time through the app settings or by contacting our support team."
            )

            LegalSection(
                title = "5. Contact Us",
                content = "If you have any questions about this Privacy Policy, please contact us at support@cropguard.ai"
            )
        }
    }
}

@Composable
fun LegalSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CropGuardColors.OnBackground
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = CropGuardColors.OnBackgroundSecondary,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
