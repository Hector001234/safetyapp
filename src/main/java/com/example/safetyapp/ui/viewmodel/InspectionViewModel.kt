package com.example.safetyapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safetyapp.data.entities.*
import com.example.safetyapp.data.repository.SafetyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class InspectionUiState(
    val items: List<ChecklistItemEntity> = emptyList(),
    val responses: Map<Long, Boolean> = emptyMap(),
    val isCriticalIncidence: Boolean = false,
    val complianceScore: Float = 0f,
    val requiresReinspection: Boolean = false,
    val canSubmit: Boolean = false,
    val title: String = "",
    val description: String = "",
    val photoPath: String? = null,
    val showSuccessMessage: Boolean = false,
    val inspections: List<InspectionEntity> = emptyList(),
    val incidences: List<IncidenceEntity> = emptyList(),
    val currentLiveTime: String = ""
)

class InspectionViewModel(private val repository: SafetyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(InspectionUiState())
    val uiState: StateFlow<InspectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allItems.collect { items ->
                _uiState.update { it.copy(items = items) }
            }
        }
        viewModelScope.launch {
            repository.allInspections.collect { inspections ->
                _uiState.update { it.copy(inspections = inspections) }
            }
        }
        viewModelScope.launch {
            repository.allIncidences.collect { incidences ->
                _uiState.update { it.copy(incidences = incidences) }
            }
        }
        startLiveClock()
    }

    private fun startLiveClock() {
        viewModelScope.launch {
            while (true) {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                val currentTime = sdf.format(Date())
                _uiState.update { it.copy(currentLiveTime = currentTime) }
                kotlinx.coroutines.delay(1000)
            }
        }
    }

    fun onTitleChanged(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
        validateSubmission()
    }

    fun onDescriptionChanged(newDesc: String) {
        _uiState.update { it.copy(description = newDesc) }
        validateSubmission()
    }

    fun onPhotoAttached(path: String) {
        _uiState.update { it.copy(photoPath = path) }
        validateSubmission()
    }

    fun onResponseChanged(itemId: Long, isConform: Boolean) {
        val newResponses = _uiState.value.responses.toMutableMap()
        newResponses[itemId] = isConform
        _uiState.update { it.copy(responses = newResponses) }
        validateSubmission()
    }

    private fun validateSubmission() {
        val state = _uiState.value
        val items = state.items
        val responses = state.responses

        val hasAnyCriticalFailure = responses.any { (id, conform) ->
            val item = items.find { it.id == id }
            item?.criticality == Criticality.ALTO && !conform
        }

        val totalResponded = responses.size
        val conformCount = responses.values.count { it }
        val score = if (totalResponded > 0) (conformCount.toFloat() / totalResponded.toFloat()) * 100 else 0f
        
        val requiresReinspection = score < 85f && totalResponded == items.size

        val canSubmit = state.title.isNotBlank() && responses.isNotEmpty() && (!hasAnyCriticalFailure || (state.description.isNotBlank() && state.photoPath != null))

        _uiState.update {
            it.copy(
                isCriticalIncidence = hasAnyCriticalFailure,
                complianceScore = score,
                requiresReinspection = requiresReinspection,
                canSubmit = canSubmit
            )
        }
    }

    fun submitInspection(lat: Double?, lon: Double?) {
        viewModelScope.launch {
            val state = _uiState.value
            val now = System.currentTimeMillis()
            
            // Create record with precise current timestamp
            val inspectionId = repository.insertInspection(
                InspectionEntity(
                    title = state.title,
                    description = state.description,
                    complianceScore = state.complianceScore,
                    timestamp = now
                )
            )

            state.responses.forEach { (itemId, isConform) ->
                if (!isConform) {
                    repository.insertIncidence(
                        IncidenceEntity(
                            inspectionId = inspectionId,
                            checklistItemId = itemId,
                            status = IncidenceStatus.ABIERTO,
                            evidencePhotoPath = state.photoPath,
                            evidenceNotes = state.description,
                            latitude = lat,
                            longitude = lon,
                            timestamp = now
                        )
                    )
                }
            }
            
            _uiState.update { 
                it.copy(
                    showSuccessMessage = true,
                    title = "",
                    description = "",
                    responses = emptyMap(),
                    photoPath = null,
                    complianceScore = 0f,
                    isCriticalIncidence = false
                )
            }
        }
    }

    fun dismissSuccessMessage() {
        _uiState.update { it.copy(showSuccessMessage = false) }
    }
}
