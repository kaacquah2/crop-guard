package com.cropguard.ai.presentation.screens.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.theme.CropGuardColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> OnboardingPage(
                        icon = Icons.Default.Eco,
                        title = stringResource(R.string.onboarding_title_1),
                        body = stringResource(R.string.onboarding_body_1),
                        showLanguagePicker = true,
                        currentLanguage = viewModel.currentLanguage.collectAsState().value,
                        onLanguageSelected = { viewModel.setLanguage(it) }
                    )
                    1 -> OnboardingPage(
                        icon = Icons.Default.CameraAlt,
                        title = stringResource(R.string.onboarding_title_2),
                        body = stringResource(R.string.onboarding_body_2)
                    )
                    2 -> OnboardingPage(
                        icon = Icons.Default.FactCheck,
                        title = stringResource(R.string.onboarding_title_3),
                        body = stringResource(R.string.onboarding_body_3)
                    )
                }
            }

            if (pagerState.currentPage < 2) {
                TextButton(
                    onClick = { scope.launch { pagerState.scrollToPage(2) } },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(
                        stringResource(R.string.onboarding_skip),
                        style = MaterialTheme.typography.titleSmall,
                        color = CropGuardColors.Primary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(3) { index ->
                    val color = if (pagerState.currentPage == index) CropGuardColors.Primary else Color.LightGray
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            if (pagerState.currentPage == 2) {
                PrimaryButton(
                    text = stringResource(R.string.onboarding_start),
                    onClick = { viewModel.completeOnboarding(onNavigateToHome) }
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.onboarding_get_started),
                    onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } }
                )
            }
            
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun OnboardingPage(
    icon: ImageVector,
    title: String,
    body: String,
    showLanguagePicker: Boolean = false,
    currentLanguage: com.cropguard.ai.util.LanguageManager.Language? = null,
    onLanguageSelected: (com.cropguard.ai.util.LanguageManager.Language) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(120.dp),
            tint = CropGuardColors.Primary
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge.copy(
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                color = CropGuardColors.OnBackgroundSecondary
            )
        )

        if (showLanguagePicker && currentLanguage != null) {
            Spacer(Modifier.height(40.dp))
            Text(
                stringResource(R.string.settings_language_select),
                style = MaterialTheme.typography.labelMedium,
                color = CropGuardColors.Primary
            )
            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.cropguard.ai.util.LanguageManager.Language.values().take(2).forEach { language ->
                    FilterChip(
                        selected = language == currentLanguage,
                        onClick = { onLanguageSelected(language) },
                        label = { Text(language.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CropGuardColors.Primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}
