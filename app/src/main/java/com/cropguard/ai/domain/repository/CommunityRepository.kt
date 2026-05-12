package com.cropguard.ai.domain.repository

import com.cropguard.ai.domain.model.CommunityPost
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {
    fun observePosts(userId: String): Flow<List<CommunityPost>>
    suspend fun addPost(userId: String, post: CommunityPost)
    suspend fun ensureSeedPostsIfEmpty(userId: String)
    /** Toggle like on a post; returns the updated like count. */
    suspend fun toggleLike(postId: String, userId: String): Int
    /** Submit a moderation report for a post. */
    suspend fun reportPost(postId: String, userId: String)
    suspend fun postUpdate(title: String, body: String, tag: String)
}
