package com.example.safetyapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.safetyapp.data.entities.*
import com.example.safetyapp.ui.viewmodel.InspectionUiState
import com.example.safetyapp.ui.viewmodel.InspectionViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionScreen(viewModel: InspectionViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showHistory by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.showSuccessMessage) {
        if (uiState.showSuccessMessage) {
            Toast.makeText(context, "Inspección guardada exitosamente", Toast.LENGTH_SHORT).show()
            viewModel.dismissSuccessMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Safety Inspector") },
                actions = {
                    IconButton(onClick = { showHistory = !showHistory }) {
                        Icon(
                            imageVector = if (showHistory) Icons.Default.EditNote else Icons.Default.History,
                            contentDescription = "Ver Historial"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (showHistory) {
            HistoryScreen(uiState.inspections, uiState.incidences, uiState.items, Modifier.padding(padding))
        } else {
            InspectionForm(uiState, viewModel, Modifier.padding(padding))
        }
    }
}

@Composable
fun InspectionForm(uiState: InspectionUiState, viewModel: InspectionViewModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Form Header: Title and Description
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "Fecha: ${uiState.currentLiveTime}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = { viewModel.onTitleChanged(it) },
                    label = { Text("Nombre de la Inspección (ej. Bodega Norte)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.onDescriptionChanged(it) },
                    label = { Text("Descripción general / Observaciones") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        }

        if (uiState.isCriticalIncidence) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "INCIDENCIA CRÍTICA: Se requiere descripción y foto.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "Puntaje de Cumplimiento: ${uiState.complianceScore.toInt()}%",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            color = if (uiState.complianceScore < 85) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            val grouped = uiState.items.groupBy { it.category }
            grouped.forEach { (category, items) ->
                item {
                    CategoryHeader(category)
                }
                items(items) { item ->
                    ChecklistItemRow(
                        item = item,
                        isConform = uiState.responses[item.id] ?: true,
                        onChanged = { viewModel.onResponseChanged(item.id, it) }
                    )
                }
            }

            item {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { viewModel.onPhotoAttached("evidencia_${System.currentTimeMillis()}.jpg") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.photoPath != null) Color.Gray else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(if (uiState.photoPath != null) "Foto Adjuntada ✅" else "Adjuntar Foto")
                        }
                    }
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Button(
                        onClick = { viewModel.submitInspection(0.0, 0.0) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.canSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uiState.canSubmit) MaterialTheme.colorScheme.primary else Color.LightGray
                        )
                    ) {
                        Text("FINALIZAR Y GUARDAR")
                    }
                    
                    if (uiState.requiresReinspection) {
                        Text(
                            "⚠️ Requiere reinspección en 24h (Bajo rendimiento).",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    inspections: List<InspectionEntity>,
    incidences: List<IncidenceEntity>,
    checklistItems: List<ChecklistItemEntity>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Historial de Inspecciones", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        if (inspections.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay inspecciones guardadas.")
            }
        } else {
            LazyColumn {
                items(inspections) { inspection ->
                    val relatedIncidences = incidences.filter { it.inspectionId == inspection.id }
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = inspection.title, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${inspection.complianceScore.toInt()}%",
                                    color = if (inspection.complianceScore < 85) Color.Red else Color(0xFF008000),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = inspection.description, style = MaterialTheme.typography.bodyMedium)
                            
                            val date = Date(inspection.timestamp)
                            val format = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                            Text(
                                text = "Realizada: ${format.format(date)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )

                            if (relatedIncidences.isNotEmpty()) {
                                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                Text("Hallazgos (${relatedIncidences.size}):", style = MaterialTheme.typography.labelMedium)
                                relatedIncidences.forEach { incidence ->
                                    val item = checklistItems.find { it.id == incidence.checklistItemId }
                                    Text(
                                        text = "• ${item?.itemName ?: "Ítem"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryHeader(category: Category) {
    Text(
        text = when (category) {
            Category.EPP -> "A. Protección Personal (EPP)"
            Category.MACHINERY -> "B. Maquinaria y Herramientas"
            Category.ENVIRONMENT -> "C. Entorno de Trabajo"
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSecondaryContainer
    )
}

@Composable
fun ChecklistItemRow(item: ChecklistItemEntity, isConform: Boolean, onChanged: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(item.itemName) },
        supportingContent = { 
            Text("Criticidad: ${item.criticality}", style = MaterialTheme.typography.bodySmall)
        },
        trailingContent = {
            Switch(checked = isConform, onCheckedChange = onChanged)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun InspectionScreenPreview() {
    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.White)) {
            Text("Preview de la pantalla de inspección")
        }
    }
}
