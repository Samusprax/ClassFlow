package com.example.classeviva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.classeviva.api.clearSession
import com.example.classeviva.api.executeLogin
import com.example.classeviva.api.grep.fetchHomeworks
import com.example.classeviva.api.grep.fetchStudentId
import com.example.classeviva.data.Homework
import com.example.classeviva.data.clearCredentials
import com.example.classeviva.data.homeworkList
import com.example.classeviva.data.isLoggedInStored
import com.example.classeviva.data.loadCredentials
import com.example.classeviva.data.setLoggedIn
import com.example.classeviva.ui.agenda.AgendaScreen
import com.example.classeviva.ui.auth.LoginScreen
import com.example.classeviva.ui.dashboard.DashboardScreen
import com.example.classeviva.ui.navigation.FloatingNavScaffold
import com.example.classeviva.ui.settings.SettingsScreen
import com.example.classeviva.ui.theme.ClassevivaTheme
import com.example.classeviva.ui.theme.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ClassevivaApp()
        }
    }
}

@Composable
fun ClassevivaApp() {
    var selectedRoute by rememberSaveable { mutableStateOf("agenda") }
    var themeModeName by rememberSaveable { mutableStateOf(ThemeMode.System.name) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var homeworks by remember { mutableStateOf(emptyList<Homework>()) }

    val themeMode = ThemeMode.valueOf(themeModeName)
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun loadHomeworkData() {
        scope.launch {
            val studentId = fetchStudentId() ?: return@launch
            homeworks = fetchHomeworks(studentId)
        }
    }

    // Controlla all'avvio se esiste una sessione salvata e prova il login automatico.
    LaunchedEffect(Unit) {
        try {
            if (context.isLoggedInStored()) {
                val creds = context.loadCredentials()
                if (creds != null) {
                    val result = executeLogin(creds.username, creds.password)
                    if (result.success) {
                        isLoggedIn = true
                        loadHomeworkData()
                    } else {
                        context.clearCredentials()
                        clearSession()
                    }
                }
            }
        } finally {
            isLoading = false
        }
    }

    fun logout() {
        isLoggedIn = false
        homeworks = emptyList()
        scope.launch {
            context.setLoggedIn(false)
            context.clearCredentials()
            clearSession()
        }
    }

    ClassevivaTheme(darkTheme = themeMode.isDark(systemDark)) {
        when {
            isLoading -> LoadingScreen()

            !isLoggedIn -> LoginScreen(
                onLoginSuccess = {
                    isLoggedIn = true
                    scope.launch { context.setLoggedIn(true) }
                    loadHomeworkData()
                }
            )

            else -> FloatingNavScaffold(
                selectedRoute = selectedRoute,
                onRouteSelected = { selectedRoute = it }
            ) {
                AnimatedContent(
                    targetState = selectedRoute,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                            fadeOut(animationSpec = tween(140))
                    },
                    label = "ScreenTransition"
                ) { route ->
                    when (route) {
                        "agenda" -> AgendaScreen()
                        "dashboard" -> DashboardScreen(homeworks = homeworks)
                        "settings" -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = { themeModeName = it.name },
                            onLogout = ::logout
                        )
                        else -> AgendaScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Caricamento...",
            style = MaterialTheme.typography.headlineSmall
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ClassevivaAppPreview() {
    ClassevivaTheme(dynamicColor = false) {
        DashboardScreen(homeworks = homeworkList)
    }
}
