package com.cropguard.ai.presentation.screens.community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.cropguard.ai.R
import com.cropguard.ai.presentation.components.CropGuardCard
import com.cropguard.ai.presentation.components.CropGuardTextField
import com.cropguard.ai.presentation.components.OfflineBanner
import com.cropguard.ai.presentation.components.PrimaryButton
import com.cropguard.ai.presentation.theme.CropGuardColors
import com.cropguard.ai.presentation.theme.maxReadableContentWidth
import com.cropguard.ai.presentation.theme.minimumTouchTarget
import com.cropguard.ai.presentation.theme.rememberDeviceClass
import com.cropguard.ai.presentation.theme.screenHorizontalPadding

@Composable
fun CommunityScreen(
    navController: NavHostController,
    viewModel: CommunityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deviceClass = rememberDeviceClass()
    val screenPadding = deviceClass.screenHorizontalPadding()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.onImageSelected(uri?.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CropGuardColors.Background),
    ) {
        OfflineBanner(isOffline = state.isOffline)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(screenPadding)
                .widthIn(max = deviceClass.maxReadableContentWidth()),
            verticalArrangement = Arrangement.spacedBy(screenPadding),
        ) {
            Text(
                text = stringResource(R.string.common_back),
                style = MaterialTheme.typography.bodyMedium,
                color = CropGuardColors.Muted,
                modifier = Modifier
                    .minimumTouchTarget()
                    .clickable { navController.popBackStack() },
            )
            Text(
                text = stringResource(R.string.feature_community_title),
                style = MaterialTheme.typography.headlineSmall,
                color = CropGuardColors.OnBackground,
            )
            CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                CropGuardTextField(
                    value = state.composerText,
                    onValueChange = viewModel::onComposerChanged,
                    label = stringResource(R.string.community_post_label),
                    placeholder = stringResource(R.string.community_post_placeholder),
                )
                if (state.selectedImageUri != null) {
                    AsyncImage(
                        model = state.selectedImageUri,
                        contentDescription = "Selected image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                        Icon(Icons.Default.Image, contentDescription = "Attach image", tint = CropGuardColors.Primary)
                    }
                    PrimaryButton(
                        text = stringResource(R.string.community_post_button),
                        onClick = viewModel::postUpdate,
                    )
                }
                if (!state.errorMessage.isNullOrBlank()) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CropGuardColors.Error,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .minimumTouchTarget()
                            .clickable { viewModel.clearError() },
                    )
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.posts, key = { it.id }) { post ->
                    CropGuardCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CropGuardColors.OnBackground,
                        )
                        Text(
                            text = "${post.author} • ${post.tag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CropGuardColors.Muted,
                        )
                        if (post.imageUri != null) {
                            AsyncImage(
                                model = post.imageUri,
                                contentDescription = "Attached image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            text = post.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = CropGuardColors.OnBackground,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        if (post.expertResponse != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(CropGuardColors.HealthyBg, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text("Expert Response", style = MaterialTheme.typography.labelMedium, color = CropGuardColors.Healthy)
                                Spacer(Modifier.height(4.dp))
                                Text(post.expertResponse, style = MaterialTheme.typography.bodySmall, color = CropGuardColors.OnBackground)
                            }
                        }
                    }
                }
            }
        }
    }
}
