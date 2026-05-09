package com.cropguard.ai.presentation.screens.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardTextField
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.navigation.NavRoute
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding

import com.cropguard.ai.util.ScreenSecurityConfiner

@Composable
fun RegisterScreen(
    navController: NavHostController,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    ScreenSecurityConfiner()
    val state by viewModel.uiState.collectAsState()
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(screenPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = deviceClass.maxReadableContentWidth()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            Text(
                text = stringResource(R.string.auth_register_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CropGuardColors.OnBackground
            )
            Text(
                text = stringResource(R.string.auth_register_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted
            )
        }

        CropGuardTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            label = stringResource(R.string.edit_profile_farmer_name).uppercase(),
            placeholder = "John Mensah",
            modifier = Modifier.fillMaxWidth()
        )
        CropGuardTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = stringResource(R.string.edit_profile_account_email).uppercase(),
            placeholder = "you@example.com",
            modifier = Modifier.fillMaxWidth()
        )
        CropGuardTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = stringResource(R.string.auth_login_button).uppercase(),
            placeholder = "••••••••••",
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        PasswordStrengthBar(password = state.password)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.Checkbox(
                checked = state.termsAccepted,
                onCheckedChange = viewModel::onTermsChanged,
                colors = androidx.compose.material3.CheckboxDefaults.colors(
                    checkedColor = CropGuardColors.PrimaryLight,
                    uncheckedColor = CropGuardColors.Border
                )
            )
            val annotatedTermsString = buildAnnotatedString {
                append(stringResource(R.string.auth_terms_checkbox_prefix))
                pushStringAnnotation(tag = "terms", annotation = NavRoute.TermsOfService.route)
                withStyle(style = SpanStyle(color = CropGuardColors.Primary, fontWeight = FontWeight.Bold)) {
                    append(stringResource(R.string.legal_terms_of_service_title))
                }
                pop()
                append(" " + stringResource(R.string.auth_terms_checkbox_and) + " ")
                pushStringAnnotation(tag = "privacy", annotation = NavRoute.PrivacyPolicy.route)
                withStyle(style = SpanStyle(color = CropGuardColors.Primary, fontWeight = FontWeight.Bold)) {
                    append(stringResource(R.string.legal_privacy_policy_title))
                }
                pop()
            }

            ClickableText(
                text = annotatedTermsString,
                style = MaterialTheme.typography.labelSmall.copy(color = CropGuardColors.Muted),
                onClick = { offset ->
                    annotatedTermsString.getStringAnnotations(tag = "terms", start = offset, end = offset)
                        .firstOrNull()?.let {
                            navController.navigate(NavRoute.TermsOfService.route)
                        }
                    annotatedTermsString.getStringAnnotations(tag = "privacy", start = offset, end = offset)
                        .firstOrNull()?.let {
                            navController.navigate(NavRoute.PrivacyPolicy.route)
                        }
                }
            )
        }

        state.errorMessageRes?.let { res ->
            Text(
                text = stringResource(res),
                color = CropGuardColors.Error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        PrimaryButton(
            text = stringResource(R.string.auth_register_title),
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading,
            onClick = {
                viewModel.onRegisterClicked {
                    navController.navigate(NavRoute.Home.route) {
                        popUpTo(NavRoute.Login.route) { inclusive = true }
                    }
                }
            },
        )
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = CropGuardColors.Primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.auth_has_account),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.auth_sign_in),
                style = MaterialTheme.typography.labelLarge,
                color = CropGuardColors.GreenXL,
                modifier = Modifier
                    .minimumTouchTarget()
                    .clickable(onClick = { navController.popBackStack() })
            )
        }
    }
}
}

@Composable
private fun PasswordStrengthBar(password: String) {
    val strength = when {
        password.length >= 12 && password.any { it.isDigit() } && password.any { !it.isLetterOrDigit() } -> 4
        password.length >= 8 && password.any { it.isDigit() } -> 3
        password.length >= 6 -> 2
        password.isNotEmpty() -> 1
        else -> 0
    }
    val labels = listOf(
        "",
        stringResource(R.string.auth_password_strength_weak),
        stringResource(R.string.auth_password_strength_medium),
        stringResource(R.string.auth_password_strength_strong),
        stringResource(R.string.auth_password_strength_strong)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 0..3) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(
                        when {
                            i < strength -> when (i) {
                                0 -> CropGuardColors.Error
                                1 -> CropGuardColors.Warning
                                else -> CropGuardColors.GreenXL
                            }
                            else -> CropGuardColors.Border
                        }
                    )
            )
        }
    }
    if (password.isNotEmpty() && labels[strength].isNotEmpty()) {
        Text(
            text = stringResource(R.string.auth_password_strength_label, labels[strength]),
            style = MaterialTheme.typography.labelSmall,
            color = CropGuardColors.Muted
        )
    }
}
