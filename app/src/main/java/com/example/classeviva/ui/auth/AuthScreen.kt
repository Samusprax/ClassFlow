package com.example.classeviva.ui.auth.auth

import com.example.classeviva.api.executeLogin
import com.example.classeviva.data.saveCredentials
import com.example.classeviva.data.SavedCredentials
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var loginResult by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Titolo della schermata
            Text(
                text = "Login ClasseViva",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Campo Username / UID
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Codice Utente / Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo Password
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // pulsante di Login
            Button(
                onClick = {
                    // Avvia la coroutine quando viene premuto il bottone
                    coroutineScope.launch {
                        isLoading = true
                        loginResult = null

                        // Chiamata reale alla funzione di rete
                        val result = executeLogin(username, password)

                        if (result.success) {
                            // Salva le credenziali per il login automatico al prossimo avvio
                            context.saveCredentials(
                                SavedCredentials(
                                    username = username,
                                    password = password
                                )
                            )
                            onLoginSuccess()
                        } else {
                            loginResult = result.errorMessage ?: "Errore: Credenziali errate o problema di rete."
                        }

                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && username.isNotBlank() && password.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Accedi")
                }
            }

            // Mostra il risultato
            if (loginResult != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = loginResult!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
