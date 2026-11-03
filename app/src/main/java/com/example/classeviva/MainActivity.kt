package com.example.classeviva

import com.example.classeviva.api.clearSession
import com.example.classeviva.api.executeLogin
import com.example.classeviva.api.grep.fetchHomeworks
import com.example.classeviva.api.grep.fetchStudentId
import com.example.classeviva.data.Homework
import com.example.classeviva.data.clearCredentials
import com.example.classeviva.data.isLoggedInStored
import com.example.classeviva.data.loadCredentials
import com.example.classeviva.data.setLoggedIn
import com.example.classeviva.ui.homework.HomeworkScreen
import com.example.classeviva.ui.agenda.AgendaScreen
import com.example.classeviva.ui.auth.auth.LoginScreen
import com.example.classeviva.ui.theme.ClassevivaTheme
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ClassevivaTheme {
                RootScreen()
            }
        }
    }
}

@Composable
fun RootScreen() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var homeworks by remember { mutableStateOf(emptyList<Homework>()) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Compiti, 1 = Agenda
    var isLoading by remember { mutableStateOf(true) }
    var autoLoginAttempted by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context: Context = LocalContext.current

    // Controllo all'avvio se c'è una sessione salvata e provo il login automatico
    if (!autoLoginAttempted) {
        autoLoginAttempted = true
        coroutineScope.launch {
            try {
                val storedLoggedIn = context.isLoggedInStored()
                if (storedLoggedIn) {
                    val creds = context.loadCredentials()
                    if (creds != null) {
                        val result = executeLogin(
                            username = creds.username,
                            password = creds.password
                        )
                        if (result.success) {
                            isLoggedIn = true
                        } else {
                            // Sessione scaduta o non valida: cancella e mostra login
                            context.clearCredentials()
                            clearSession()
                            isLoggedIn = false
                        }
                    } else {
                        isLoggedIn = false
                    }
                } else {
                    isLoggedIn = false
                }
            } catch (e: Exception) {
                isLoggedIn = false
            } finally {
                isLoading = false
            }
        }
    }

    // Quando si diventa loggati carica i compiti
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            coroutineScope.launch {
                val studentId = fetchStudentId()
                if (studentId != null) {
                    val hw = fetchHomeworks(studentId)
                    homeworks = hw
                }
            }
        }
    }

    if (isLoading) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Caricamento...",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    } else if (!isLoggedIn) {
        LoginScreen(
            onLoginSuccess = {
                isLoggedIn = true
                coroutineScope.launch {
                    context.setLoggedIn(true)
                }
            }
        )
    } else {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Tab di navigazione
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = "Compiti"
                )
                TabButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = "Agenda"
                )
            }

            Spacer(modifier = Modifier.height(-140.dp))

            // Contenuto delle schermate
            when (selectedTab) {
                0 -> HomeworkScreen(
                    homeworks = homeworks,
                    onLogout = {
                        isLoggedIn = false
                        homeworks = emptyList()
                        coroutineScope.launch {
                            context.setLoggedIn(false)
                            context.clearCredentials()
                        }
                        clearSession()
                    }
                )
                1 -> AgendaScreen(
                    onLogout = {
                        isLoggedIn = false
                        coroutineScope.launch {
                            context.setLoggedIn(false)
                            context.clearCredentials()
                        }
                        clearSession()
                    }
                )
            }
        }
    }
}

@Composable
fun TabButton(
    selected: Boolean,
    onClick: () -> Unit,
    text: String
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = Modifier
            .width(140.dp)
            .height(56.dp)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface
            )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RootScreenPreview() {
    ClassevivaTheme {
        RootScreen()
    }
}
