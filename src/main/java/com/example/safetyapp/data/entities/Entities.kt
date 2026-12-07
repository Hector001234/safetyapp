package com.example.safetyapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(tableName = "normatives")
data class NormativeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val description: String
)

enum class Criticality {
    ALTO, MEDIO, BAJO
}

enum class Category {
    EPP, MACHINERY, ENVIRONMENT
}

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = NormativeEntity::class,
            parentColumns = ["id"],
            childColumns = ["normId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val normId: Long,
    val category: Category,
    val itemName: String,
    val criticality: Criticality,
    val requiresPhoto: Boolean
)

@Entity(tableName = "inspections")
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val complianceScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)

enum class IncidenceStatus {
    ABIERTO, EN_MITIGACION, CERRADO
}

@Entity(
    tableName = "incidences",
    foreignKeys = [
        ForeignKey(
            entity = ChecklistItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["checklistItemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class IncidenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inspectionId: Long,
    val checklistItemId: Long,
    val status: IncidenceStatus,
    val evidencePhotoPath: String?,
    val evidenceNotes: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double?,
    val longitude: Double?
)
