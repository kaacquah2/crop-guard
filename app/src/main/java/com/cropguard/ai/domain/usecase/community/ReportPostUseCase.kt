package com.cropguard.ai.domain.usecase.community

import com.cropguard.ai.domain.repository.CommunityRepository

class ReportPostUseCase(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(postId: String, userId: String) {
        communityRepository.reportPost(postId, userId)
    }
}
