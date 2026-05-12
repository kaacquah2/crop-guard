package com.cropguard.ai.domain.model

/**
 * Community feed post.
 *
 * Extended with engagement fields (likes, reportCount), a timestamp so the feed
 * can be sorted by recency, and a [cropType] tag so farmers can filter by crop.
 */
data class CommunityPost(
    val id: String,
    val author: String,
    val title: String,
    val body: String,
    val tag: String,
    val cropType: String = "",
    val timestampMs: Long = 0L,
    val likeCount: Int = 0,
    val likedByMe: Boolean = false,
    val reportCount: Int = 0,
    val imageUri: String? = null,
    val expertResponse: String? = null,
)
