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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.classeviva.api.login
import com.example.classeviva.api.whoAmI
import com.example.classeviva.ui.dashboard.DashboardScreen
import com.example.classeviva.ui.homework.HomeworkScreen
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
    var selectedRoute by rememberSaveable { mutableStateOf("home") }
    var themeModeName by rememberSaveable { mutableStateOf(ThemeMode.System.name) }
    val themeMode = ThemeMode.valueOf(themeModeName)
    val systemDark = isSystemInDarkTheme()

    ClassevivaTheme(darkTheme = themeMode.isDark(systemDark)) {
        FloatingNavScaffold(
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
                    "home" -> HomeworkScreen()
                    "dashboard" -> DashboardScreen()
                    "settings" -> SettingsScreen(
                        themeMode = themeMode,
                        onThemeModeChange = { themeModeName = it.name }
                    )
                    else -> HomeworkScreen()
                }
            }
        }
    }
}

/**
 * Small API playground kept for debugging the Classeviva endpoints.
 */
@Composable
fun TestScreen() {
    var output by remember { mutableStateOf("") }
    var output2 by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp)
    ) {
        Button(
            onClick = {
                scope.launch {
                    output = try {
                        login("redacted", "redacted").toString()
                    } catch (e: Exception) {
                        e.message ?: "Login failed"
                    }
                }
            }
        ) {
            Text("Log in")
        }

        Text(output)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    output2 = try {
                        whoAmI().toString()
                    } catch (e: Exception) {
                        e.message ?: "whoami request failed"
                    }
                }
            }
        ) {
            Text("Who am I?")
        }

        Text(output2)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ClassevivaAppPreview() {
    ClassevivaTheme(dynamicColor = false) {
        ClassevivaApp()
    }
}
