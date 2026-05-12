package com.cropguard.ai.presentation.screens.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.data.local.preferences.SessionPreferencesDataSource
import com.cropguard.ai.domain.model.CommunityPost
import com.cropguard.ai.domain.usecase.community.AddCommunityPostUseCase
import com.cropguard.ai.domain.usecase.community.ObserveCommunityPostsUseCase
import com.cropguard.ai.domain.usecase.community.ToggleLikeUseCase
import com.cropguard.ai.domain.usecase.community.ReportPostUseCase
import com.cropguard.ai.domain.usecase.settings.ObserveOfflineModeUseCase
import com.cropguard.ai.domain.usecase.connectivity.ObserveNetworkConnectivityUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/** Available topic tags a farmer can attach to a post. */
enum class PostTag(val label: String) {
    GENERAL("General"),
    DISEASE("Disease Alert"),
    TREATMENT("Treatment"),
    WEATHER("Weather"),
    MARKETPLACE("Marketplace"),
}

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val composerText: String = "",
    val selectedTag: PostTag = PostTag.GENERAL,
    val selectedCropFilter: String = "All",
    val selectedImageUri: String? = null,
    val isLoading: Boolean = true,
    val isPosting: Boolean = false,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val observeCommunityPostsUseCase: ObserveCommunityPostsUseCase,
    private val addCommunityPostUseCase: AddCommunityPostUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val reportPostUseCase: ReportPostUseCase,
    private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    observeNetworkConnectivityUseCase: ObserveNetworkConnectivityUseCase,
    observeOfflineModeUseCase: ObserveOfflineModeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    /** Posts filtered by the active crop filter. */
    val displayedPosts: List<CommunityPost>
        get() {
            val filter = _uiState.value.selectedCropFilter
            return if (filter == "All") _uiState.value.posts
            else _uiState.value.posts.filter { it.cropType.equals(filter, ignoreCase = true) }
        }

    init {
        viewModelScope.launch {
            combine(
                observeNetworkConnectivityUseCase(),
                observeOfflineModeUseCase(),
            ) { isOnline, offlinePref ->
                !isOnline || offlinePref
            }.collect { offline ->
                _uiState.update { it.copy(isOffline = offline) }
            }
        }
        viewModelScope.launch {
            sessionPreferencesDataSource.currentUserId.flatMapLatest { userId ->
                if (userId.isNullOrBlank()) flowOf(emptyList())
                else observeCommunityPostsUseCase(userId)
            }.collect { posts ->
                _uiState.update {
                    it.copy(
                        // Sort newest first
                        posts = posts.sortedByDescending { p -> p.timestampMs },
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            }
        }
    }

    fun onComposerChanged(text: String) {
        _uiState.update {
            it.copy(composerText = InputSanitizer.plainText(text, InputSanitizer.COMMUNITY_POST_MAX))
        }
    }

    fun onImageSelected(uri: String?) {
        _uiState.update { it.copy(selectedImageUri = uri) }
    }

    fun onTagSelected(tag: PostTag) {
        _uiState.update { it.copy(selectedTag = tag) }
    }

    fun onCropFilterChanged(crop: String) {
        _uiState.update { it.copy(selectedCropFilter = crop) }
    }

    fun postUpdate() {
        val body = InputSanitizer.plainText(_uiState.value.composerText, InputSanitizer.COMMUNITY_POST_MAX)
        if (body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Write a message before posting.") }
            return
        }
        viewModelScope.launch {
            val userId = sessionPreferencesDataSource.currentUserId.first()
            if (userId.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Sign in to post.") }
                return@launch
            }
            _uiState.update { it.copy(isPosting = true) }
            try {
                val post = CommunityPost(
                    id = UUID.randomUUID().toString(),
                    author = "You",
                    title = _uiState.value.selectedTag.label,
                    body = body,
                    tag = _uiState.value.selectedTag.label,
                    timestampMs = System.currentTimeMillis(),
                    imageUri = _uiState.value.selectedImageUri
                )
                addCommunityPostUseCase(userId, post)
                _uiState.update {
                    it.copy(
                        composerText = "",
                        selectedImageUri = null,
                        isPosting = false,
                        errorMessage = null,
                        successMessage = "Posted!",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isPosting = false, errorMessage = "Failed to post. Try again.")
                }
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            val userId = sessionPreferencesDataSource.currentUserId.first() ?: return@launch
            try {
                toggleLikeUseCase(postId, userId)
                // Optimistic local update
                _uiState.update { state ->
                    state.copy(
                        posts = state.posts.map { p ->
                            if (p.id == postId) {
                                val wasLiked = p.likedByMe
                                p.copy(
                                    likedByMe = !wasLiked,
                                    likeCount = if (wasLiked) (p.likeCount - 1).coerceAtLeast(0)
                                    else p.likeCount + 1,
                                )
                            } else p
                        }
                    )
                }
            } catch (_: Exception) { /* silent — the UI still reflects local state */ }
        }
    }

    fun reportPost(postId: String) {
        viewModelScope.launch {
            val userId = sessionPreferencesDataSource.currentUserId.first() ?: return@launch
            try {
                reportPostUseCase(postId, userId)
                _uiState.update { it.copy(successMessage = "Report submitted. Thank you.") }
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Could not send report. Try again.") }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
    fun clearSuccess() = _uiState.update { it.copy(successMessage = null) }
}
