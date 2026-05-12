package com.cropguard.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val author: String,
    val title: String,
    val body: String,
    val tag: String,
    val createdAtMillis: Long,
    val synced: Boolean = false,
    val imageUri: String? = null,
    val expertResponse: String? = null,
)
