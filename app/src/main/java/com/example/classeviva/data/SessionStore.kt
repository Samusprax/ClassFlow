package com.example.classeviva.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private const val FILE_NAME = "classeviva_session"

val Context.sessionStore by preferencesDataStore(FILE_NAME)

// Chiavi di archiviazione
private val KEY_USERNAME = stringPreferencesKey("username")
private val KEY_PASSWORD = stringPreferencesKey("password")
private val KEY_IS_LOGGED_IN = stringPreferencesKey("isLoggedIn")

data class SavedCredentials(
    val username: String,
    val password: String
)

suspend fun Context.saveCredentials(creds: SavedCredentials) {
    sessionStore.edit { prefs ->
        prefs[KEY_USERNAME] = creds.username
        prefs[KEY_PASSWORD] = creds.password
    }
}

suspend fun Context.loadCredentials(): SavedCredentials? {
    return sessionStore.data.first().let { prefs ->
        val username = prefs[KEY_USERNAME] ?: return null
        val password = prefs[KEY_PASSWORD] ?: return null
        SavedCredentials(
            username = username,
            password = password
        )
    }
}

suspend fun Context.clearCredentials() {
    sessionStore.edit { prefs ->
        prefs.remove(KEY_USERNAME)
        prefs.remove(KEY_PASSWORD)
        prefs.remove(KEY_IS_LOGGED_IN)
    }
}

suspend fun Context.isLoggedInStored(): Boolean {
    return sessionStore.data.first().let { prefs ->
        prefs[KEY_IS_LOGGED_IN] == "true"
    }
}

suspend fun Context.setLoggedIn(flag: Boolean) {
    sessionStore.edit { prefs ->
        if (flag) {
            prefs[KEY_IS_LOGGED_IN] = "true"
        } else {
            prefs.remove(KEY_IS_LOGGED_IN)
        }
    }
}
