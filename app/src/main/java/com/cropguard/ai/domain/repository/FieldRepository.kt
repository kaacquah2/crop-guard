package com.cropguard.ai.domain.repository

import com.cropguard.ai.data.local.dao.FieldDao
import com.cropguard.ai.data.local.entity.FieldEntity
import com.cropguard.ai.domain.model.Field
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FieldRepository @Inject constructor(
    private val fieldDao: FieldDao
) {
    fun getFields(userId: String): Flow<List<Field>> {
        return fieldDao.getFieldsForUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun saveField(field: Field) {
        fieldDao.insert(field.toEntity())
    }

    suspend fun deleteField(field: Field) {
        fieldDao.delete(field.toEntity())
    }

    private fun FieldEntity.toDomain() = Field(
        id = id,
        name = name,
        cropType = cropType,
        sizeHectares = sizeHectares,
        plantingDate = plantingDate,
        userId = userId
    )

    private fun Field.toEntity() = FieldEntity(
        id = id,
        name = name,
        cropType = cropType,
        sizeHectares = sizeHectares,
        plantingDate = plantingDate,
        userId = userId
    )
}
