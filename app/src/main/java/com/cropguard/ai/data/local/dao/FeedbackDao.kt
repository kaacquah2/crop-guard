package com.cropguard.ai.data.local.dao

import androidx.room.*
import com.cropguard.ai.data.local.entity.FeedbackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedbackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feedback: FeedbackEntity)

    @Query("SELECT * FROM feedback_corrections WHERE isUploaded = 0")
    suspend fun getPendingFeedback(): List<FeedbackEntity>

    @Update
    suspend fun update(feedback: FeedbackEntity)

    @Delete
    suspend fun delete(feedback: FeedbackEntity)
}
