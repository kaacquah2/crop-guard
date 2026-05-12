package com.cropguard.ai.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cropguard.ai.data.local.dao.CommunityDao
import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.dao.TreatmentCompletionDao
import com.cropguard.ai.data.local.dao.UserDao
import com.cropguard.ai.data.local.DetectionDao
import com.cropguard.ai.data.local.AchievementDao
import com.cropguard.ai.data.local.entity.CommunityPostEntity
import com.cropguard.ai.data.local.entity.ScanEntity
import com.cropguard.ai.data.local.entity.TreatmentCompletionEntity
import com.cropguard.ai.data.local.entity.UserEntity
import com.cropguard.ai.data.local.DetectionEntity
import com.cropguard.ai.data.local.AchievementEntity

/**
 * Main Room database for CropGuard AI.
 */
@Database(
    entities = [
        ScanEntity::class,
        UserEntity::class,
        CommunityPostEntity::class,
        TreatmentCompletionEntity::class,
        DetectionEntity::class,
        AchievementEntity::class,
        com.cropguard.ai.data.local.entity.FeedbackEntity::class,
        com.cropguard.ai.data.local.entity.FieldEntity::class
    ],
    version = 10,
    exportSchema = true
)
abstract class CropGuardDatabase : RoomDatabase() {

    /**
     * Provides access to scan-related operations.
     */
    abstract fun scanDao(): ScanDao

    /**
     * Provides access to user-related operations.
     */
    abstract fun userDao(): UserDao

    abstract fun communityDao(): CommunityDao

    abstract fun treatmentCompletionDao(): TreatmentCompletionDao

    abstract fun detectionDao(): DetectionDao

    abstract fun achievementDao(): AchievementDao

    abstract fun feedbackDao(): com.cropguard.ai.data.local.dao.FeedbackDao

    abstract fun fieldDao(): com.cropguard.ai.data.local.dao.FieldDao
}

