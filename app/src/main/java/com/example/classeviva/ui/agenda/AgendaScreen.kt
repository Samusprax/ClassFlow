package com.example.classeviva.ui.agenda

import com.example.classeviva.api.grep.fetchAgenda
import com.example.classeviva.api.grep.fetchStudentId
import com.example.classeviva.data.Homework
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(onLogout: () -> Unit = {}) {
    var agendaItems by remember { mutableStateOf(emptyList<Homework>()) }
    var isLoading by remember { mutableStateOf(true) }
    var agendaLoaded by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Carica l'agenda quando la schermata diventa visibile
    LaunchedEffect(agendaLoaded) {
        if (!agendaLoaded) {
            agendaLoaded = true
            coroutineScope.launch {
                try {
                    val studentId = fetchStudentId()
                    if (studentId != null) {
                        val dateFrom = LocalDate.now().minusMonths(1)
                            .format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                        val dateTo = LocalDate.now().plusMonths(6)
                            .format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                        val events = fetchAgenda(studentId, dateFrom, dateTo)
                        agendaItems = events
                    }
                } catch (e: Exception) {
                    agendaItems = emptyList()
                } finally {
                    isLoading = false
                }
            }
        }
    }

    if (isLoading) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Caricamento agenda...",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Agenda",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Text("Esci")
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "Agenda events",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(agendaItems) { event ->
                    AgendaCard(event = event)
                }

                if (agendaItems.isEmpty()) {
                    item {
                        Text(
                            "Nessun evento in agenda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AgendaScreenPreview() {
    AgendaScreen()
}
