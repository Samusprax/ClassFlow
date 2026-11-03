package com.example.classeviva

import com.example.classeviva.api.clearSession
import com.example.classeviva.api.executeLogin
import com.example.classeviva.data.clearCredentials
import com.example.classeviva.data.isLoggedInStored
import com.example.classeviva.data.loadCredentials
import com.example.classeviva.data.setLoggedIn
import com.example.classeviva.ui.homework.HomeworkScreen
import com.example.classeviva.ui.auth.auth.LoginScreen
import com.example.classeviva.ui.theme.ClassevivaTheme
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    var isLoading by remember { mutableStateOf(true) }
    var autoLoginAttempted by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context: Context = LocalContext.current

    // Controllo all'avvio se c'è una sessione salvata e prova il login automatico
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
        HomeworkScreen(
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

@Preview(showBackground = true)
@Composable
fun RootScreenPreview() {
    ClassevivaTheme {
        RootScreen()
    }
}
