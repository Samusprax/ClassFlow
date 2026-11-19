package com.example.classeviva.api

import com.example.classeviva.api.okHttpClient
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query

const val auth_url = "https://web.spaggiari.eu/auth-p7/app/default/AuthApi4.php?a=aLoginPwd"

// Retrofit per autenticazione
val authRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val authApi = authRetrofit.create(AuthApi::class.java)

// nterfaccia API Auth
interface AuthApi {
    @FormUrlEncoded
    @POST("auth-p7/app/default/AuthApi4.php")
    suspend fun login(
        @Query("a") action: String = "aLoginPwd",
        @Field("uid") username: String,
        @Field("pwd") password: String
    ): Response<ResponseBody>
}

//Risultato semplificato del login
data class LoginResult(
    val success: Boolean,
    val loggedIn: Boolean,
    val verified: Boolean,
    val actionRequested: String?,
    val errorMessage: String?,
    val accountId: Int?,
    val accountName: String?
)

//Funzione di login chiamata da AuthScreen.kt
suspend fun executeLogin(
    username: String,
    password: String
): LoginResult {
    return try {
        val response = authApi.login(
            username = username,
            password = password
        )

        val result: LoginResult
        if (!response.isSuccessful) {
            result = LoginResult(
                success = false,
                loggedIn = false,
                verified = false,
                actionRequested = null,
                errorMessage = "Errore HTTP ${response.code()}",
                accountId = null,
                accountName = null
            )
        } else {
            val body = response.body()
            if (body == null) {
                result = LoginResult(
                    success = false,
                    loggedIn = false,
                    verified = false,
                    actionRequested = null,
                    errorMessage = "Risposta vuota",
                    accountId = null,
                    accountName = null
                )
            } else {
                val json = JsonParser.parseString(body.string()).asJsonObject
                val data = json.getAsJsonObject("data")
                val auth = data?.getAsJsonObject("auth")

                val loggedIn = auth?.get("loggedIn")?.getAsBoolean() ?: false
                val verified = auth?.get("verified")?.getAsBoolean() ?: false
                val actionRequested = auth?.get("actionRequested")?.getAsString()
                val errors = auth?.getAsJsonArray("errors")

                val errorMessage = if (errors != null && errors.size() > 0) errors.get(0).getAsString() else null

                val accountInfo = auth?.getAsJsonObject("accountInfo")
                val accountId = accountInfo?.get("id")?.getAsInt()
                val accountName = if (accountInfo != null) {
                    val nome = accountInfo.get("nome")?.getAsString() ?: ""
                    val cognome = accountInfo.get("cognome")?.getAsString() ?: ""
                    if (nome.isNotBlank() || cognome.isNotBlank()) "$nome $cognome".trim() else null
                } else null

                when {
                    loggedIn -> {
                        result = LoginResult(
                            success = true,
                            loggedIn = true,
                            verified = verified,
                            actionRequested = actionRequested,
                            errorMessage = null,
                            accountId = accountId,
                            accountName = accountName
                        )
                    }

                    verified && !loggedIn -> {
                        result = LoginResult(
                            success = false,
                            loggedIn = false,
                            verified = true,
                            actionRequested = actionRequested,
                            errorMessage = "Più account trovati: scegline uno",
                            accountId = null,
                            accountName = null
                        )
                    }

                    actionRequested == "changePasswordDialog" -> {
                        result = LoginResult(
                            success = false,
                            loggedIn = false,
                            verified = verified,
                            actionRequested = actionRequested,
                            errorMessage = "Password scaduta",
                            accountId = null,
                            accountName = null
                        )
                    }

                    else -> {
                        result = LoginResult(
                            success = false,
                            loggedIn = false,
                            verified = verified,
                            actionRequested = actionRequested,
                            errorMessage = errorMessage ?: "Credenziali errate",
                            accountId = null,
                            accountName = null
                        )
                    }
                }
            }
        }
        result
    } catch (e: Exception) {
        LoginResult(
            success = false,
            loggedIn = false,
            verified = false,
            actionRequested = null,
            errorMessage = "Errore di rete: ${e.message}",
            accountId = null,
            accountName = null
        )
    }
}
