package com.cropguard.ai.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cropguard.ai.data.local.dao.CommunityDao
import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.dao.TreatmentCompletionDao
import com.cropguard.ai.data.local.dao.UserDao
import com.cropguard.ai.data.local.DetectionDao
import com.cropguard.ai.data.local.AchievementDao
import com.cropguard.ai.data.local.db.CropGuardDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE scans ADD COLUMN remoteId TEXT")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE users ADD COLUMN farmName TEXT")
        db.execSQL("ALTER TABLE users ADD COLUMN farmLocation TEXT")
        db.execSQL("ALTER TABLE users ADD COLUMN cropTypesGrown TEXT")
        db.execSQL("ALTER TABLE users ADD COLUMN avatarUri TEXT")
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE scans ADD COLUMN modelVersion TEXT DEFAULT 'bundled-1.0'")
        db.execSQL("UPDATE scans SET modelVersion = 'bundled-1.0' WHERE modelVersion IS NULL")
        db.execSQL("ALTER TABLE scans ADD COLUMN enriched INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE scans ADD COLUMN latitude REAL")
        db.execSQL("ALTER TABLE scans ADD COLUMN longitude REAL")
    }
}

private val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE scans ADD COLUMN syncAttempts INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE scans ADD COLUMN lastSyncAttemptMillis INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE scans ADD COLUMN syncPermanentlyFailed INTEGER NOT NULL DEFAULT 0")
    }
}

private val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS community_posts (
                id TEXT NOT NULL PRIMARY KEY,
                userId TEXT NOT NULL,
                author TEXT NOT NULL,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                tag TEXT NOT NULL,
                createdAtMillis INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS treatment_completions (
                userId TEXT NOT NULL,
                scanId INTEGER NOT NULL,
                completed INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(userId, scanId)
            )
            """.trimIndent(),
        )
    }
}

private val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS detections (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId TEXT NOT NULL,
                imagePath TEXT NOT NULL,
                diseaseLabel TEXT NOT NULL,
                displayName TEXT NOT NULL,
                confidence REAL NOT NULL,
                isHealthy INTEGER NOT NULL,
                cropType TEXT NOT NULL,
                cause TEXT NOT NULL,
                treatments TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS achievements (
                id TEXT NOT NULL PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                emoji TEXT NOT NULL,
                isUnlocked INTEGER NOT NULL DEFAULT 0,
                unlockedAt INTEGER
            )
            """.trimIndent()
        )
    }
}

private val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE scans ADD COLUMN isSynced INTEGER NOT NULL DEFAULT 0")
    }
}

private val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS feedback_corrections (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                detectionId INTEGER NOT NULL,
                imagePath TEXT NOT NULL,
                originalLabel TEXT NOT NULL,
                correctedLabel TEXT NOT NULL,
                userId TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                isUploaded INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }
}

private val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS fields (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                cropType TEXT NOT NULL,
                sizeHectares REAL NOT NULL,
                plantingDate INTEGER,
                userId TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("ALTER TABLE detections ADD COLUMN fieldId TEXT")
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CropGuardDatabase =
        Room.databaseBuilder(context, CropGuardDatabase::class.java, "cropguard_db")
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10
            )
            .build()

    @Provides
    @Singleton
    fun provideScanDao(db: CropGuardDatabase): ScanDao = db.scanDao()

    @Provides
    @Singleton
    fun provideUserDao(db: CropGuardDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideCommunityDao(db: CropGuardDatabase): CommunityDao = db.communityDao()

    @Provides
    @Singleton
    fun provideTreatmentCompletionDao(db: CropGuardDatabase): TreatmentCompletionDao =
        db.treatmentCompletionDao()

    @Provides
    @Singleton
    fun provideDetectionDao(db: CropGuardDatabase): DetectionDao = db.detectionDao()

    @Provides
    @Singleton
    fun provideAchievementDao(db: CropGuardDatabase): AchievementDao = db.achievementDao()

    @Provides
    @Singleton
    fun provideFeedbackDao(db: CropGuardDatabase): com.cropguard.ai.data.local.dao.FeedbackDao = db.feedbackDao()

    @Provides
    @Singleton
    fun provideFieldDao(db: CropGuardDatabase): com.cropguard.ai.data.local.dao.FieldDao = db.fieldDao()
}
