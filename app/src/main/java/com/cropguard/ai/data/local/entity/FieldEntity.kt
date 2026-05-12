package com.cropguard.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fields")
data class FieldEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cropType: String,
    val sizeHectares: Double,
    val plantingDate: Long?,
    val userId: String
)
