package com.example.classeviva.ui.agenda

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classeviva.data.Homework

// Evento dell'agenda
typealias AgendaEvent = Homework

// Display dagenda
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaCard(event: AgendaEvent) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.subjectDesc ?: event.notes ?: "Senza titolo",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.authorName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${event.evtDatetimeBegin} → ${event.evtDatetimeEnd}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // menu a tenda
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Text("⋮", fontSize = 24.sp)
                }

                DropdownMenu(
                    shape = RoundedCornerShape(12.dp),
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("View details") },
                        onClick = ({
                            menuExpanded = false
                            showDetails = true
                        })
                    )
                }
            }
        }
    }

    // finestra di dettagli sull'evento
    if (showDetails) {
        BasicAlertDialog(
            onDismissRequest = { showDetails = false }
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .heightIn(max = 600.dp)
                        .padding(24.dp)
                ) {
                    Text(
                        "Agenda details",
                        style = MaterialTheme.typography.headlineSmall
                    )
                Spacer(modifier = Modifier.height(16.dp))

                    DetailRow("Event ID", event.evtId.toString())
                    DetailRow("Event code", event.evtCode)
                    DetailRow("Start", event.evtDatetimeBegin)
                    DetailRow("End", event.evtDatetimeEnd)
                    DetailRow("Full day", event.isFullDay.toString())
                    DetailRow("Notes", event.notes ?: "null")
                    DetailRow("Teacher", event.authorName)
                    DetailRow("Class", event.classDesc)
                    DetailRow("Subject ID", event.subjectId?.toString() ?: "null")
                    DetailRow("Subject", event.subjectDesc ?: "null")
                    DetailRow("Homework ID", event.homeworkId?.toString() ?: "null")

                    TextButton(
                        onClick = { showDetails = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
