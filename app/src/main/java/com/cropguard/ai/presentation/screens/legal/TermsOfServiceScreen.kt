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
fun TermsOfServiceScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.legal_terms_of_service_title)) },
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
                title = "1. Acceptance of Terms",
                content = "By using CropGuard AI, you agree to be bound by these Terms of Service. If you do not agree to these terms, please do not use the application."
            )

            LegalSection(
                title = "2. Use of AI Suggestions",
                content = "The disease detection provided by CropGuard AI is based on artificial intelligence and is intended for informational purposes only. It is NOT a replacement for professional agronomist advice. Always consult with an expert before making significant agricultural decisions or applying chemical treatments."
            )

            LegalSection(
                title = "3. User Conduct",
                content = "You agree to use CropGuard AI only for lawful purposes. You are responsible for any content you share within the community features."
            )

            LegalSection(
                title = "4. Intellectual Property",
                content = "The CropGuard AI application, its logo, and the underlying AI models are the property of the CropGuard team. You may not reproduce or reverse engineer any part of the app."
            )

            LegalSection(
                title = "5. Limitation of Liability",
                content = "CropGuard AI is provided \"as is\". We are not liable for any crop loss, financial loss, or damages resulting from the use or misuse of the app's suggestions."
            )

            LegalSection(
                title = "6. Changes to Terms",
                // Corrected escaping for double quotes in the content string
                content = "We reserve the right to modify these terms at any time. Your continued use of the app constitutes acceptance of the updated terms."
            )
        }
    }
}
