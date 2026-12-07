package com.example.safetyapp.data.repository

import com.example.safetyapp.data.database.ChecklistDao
import com.example.safetyapp.data.database.IncidenceDao
import com.example.safetyapp.data.database.InspectionDao
import com.example.safetyapp.data.database.NormativeDao
import com.example.safetyapp.data.entities.*
import kotlinx.coroutines.flow.Flow

class SafetyRepository(
    private val normativeDao: NormativeDao,
    private val checklistDao: ChecklistDao,
    private val incidenceDao: IncidenceDao,
    private val inspectionDao: InspectionDao
) {
    val allNorms: Flow<List<NormativeEntity>> = normativeDao.getAllNorms()
    val allItems: Flow<List<ChecklistItemEntity>> = checklistDao.getAllItems()
    val allInspections: Flow<List<InspectionEntity>> = inspectionDao.getAllInspections()
    val allIncidences: Flow<List<IncidenceEntity>> = incidenceDao.getAllIncidences()

    fun getItemsByCategory(category: Category): Flow<List<ChecklistItemEntity>> =
        checklistDao.getItemsByCategory(category)

    suspend fun insertInspection(inspection: InspectionEntity): Long {
        return inspectionDao.insert(inspection)
    }

    suspend fun insertIncidence(incidence: IncidenceEntity) {
        incidenceDao.insert(incidence)
    }

    suspend fun insertNorm(norm: NormativeEntity) = normativeDao.insert(norm)
    suspend fun insertChecklistItem(item: ChecklistItemEntity) = checklistDao.insert(item)
}
