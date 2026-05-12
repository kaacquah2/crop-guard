package com.cropguard.ai.data.local.dao

import androidx.room.*
import com.cropguard.ai.data.local.entity.FieldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(field: FieldEntity)

    @Query("SELECT * FROM fields WHERE userId = :userId")
    fun getFieldsForUser(userId: String): Flow<List<FieldEntity>>

    @Query("SELECT * FROM fields WHERE id = :fieldId")
    suspend fun getFieldById(fieldId: String): FieldEntity?

    @Delete
    suspend fun delete(field: FieldEntity)
}
