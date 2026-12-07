package com.example.safetyapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.safetyapp.data.database.InspectionDatabase
import com.example.safetyapp.data.repository.SafetyRepository
import com.example.safetyapp.ui.screens.InspectionScreen
import com.example.safetyapp.ui.viewmodel.InspectionViewModel
import com.example.safetyapp.data.entities.*
import com.example.safetyapp.ui.theme.SafetyAppTheme
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val db = InspectionDatabase.getDatabase(this)
        val repository = SafetyRepository(
            db.normativeDao(),
            db.checklistDao(),
            db.incidenceDao(),
            db.inspectionDao()
        )
        
        setContent {
            SafetyAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: InspectionViewModel = viewModel(
                        factory = object : ViewModelProvider.Factory {
                            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                return InspectionViewModel(repository) as T
                            }
                        }
                    )
                    
                    LaunchedEffect(Unit) {
                        val items = repository.allItems.first()
                        if (items.isEmpty()) {
                            seedDatabase(repository)
                        }
                    }
                    
                    InspectionScreen(viewModel)
                }
            }
        }
    }

    private suspend fun seedDatabase(repository: SafetyRepository) {
        val normHeight = NormativeEntity(code = "NOM-009-STPS-2011", description = "Trabajos en altura")
        val normFire = NormativeEntity(code = "NOM-002-STPS-2010", description = "Prevención de incendios")
        
        repository.insertNorm(normHeight)
        repository.insertNorm(normFire)
        
        repository.insertChecklistItem(ChecklistItemEntity(normId = 1, category = Category.EPP, itemName = "Casco de seguridad", criticality = Criticality.MEDIO, requiresPhoto = false))
        repository.insertChecklistItem(ChecklistItemEntity(normId = 1, category = Category.EPP, itemName = "Calzado de protección", criticality = Criticality.MEDIO, requiresPhoto = false))
        repository.insertChecklistItem(ChecklistItemEntity(normId = 1, category = Category.EPP, itemName = "Arnés y líneas de vida", criticality = Criticality.ALTO, requiresPhoto = true))
        
        repository.insertChecklistItem(ChecklistItemEntity(normId = 2, category = Category.MACHINERY, itemName = "Extintores de incendios", criticality = Criticality.ALTO, requiresPhoto = true))
        repository.insertChecklistItem(ChecklistItemEntity(normId = 1, category = Category.MACHINERY, itemName = "Andamios y plataformas", criticality = Criticality.ALTO, requiresPhoto = true))
        
        repository.insertChecklistItem(ChecklistItemEntity(normId = 2, category = Category.ENVIRONMENT, itemName = "Vías de evacuación", criticality = Criticality.ALTO, requiresPhoto = true))
    }
}
