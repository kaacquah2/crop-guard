package com.cropguard.ai.domain.repository

import com.cropguard.ai.data.local.dao.FeedbackDao
import com.cropguard.ai.data.local.entity.FeedbackEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedbackRepository @Inject constructor(
    private val feedbackDao: FeedbackDao
) {
    suspend fun saveFeedback(feedback: FeedbackEntity) {
        feedbackDao.insert(feedback)
    }

    suspend fun getPendingFeedback(): List<FeedbackEntity> {
        return feedbackDao.getPendingFeedback()
    }

    suspend fun markAsUploaded(feedback: FeedbackEntity) {
        feedbackDao.update(feedback.copy(isUploaded = true))
    }
}
