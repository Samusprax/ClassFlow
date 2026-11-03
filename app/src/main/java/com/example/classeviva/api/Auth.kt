package com.example.classeviva.api

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query
import kotlin.random.Random

const val auth_url = "https://web.spaggiari.eu/auth-p7/app/default/AuthApi4.php?a=aLoginPwd"

// Header che imitano un browser
private val SPOOF_HEADERS = mapOf(
    "User-Agent" to "Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:157.0) Gecko/20100101 Firefox/157.0",
    "Accept" to "*/*",
    "Accept-Language" to "it-IT,it;q=0.9,en-US;q=0.8,en;q=0.7",
    "Origin" to "https://web.spaggiari.eu",
    "Referer" to "https://web.spaggiari.eu/home/app/default/login.php?target=atv&mode=",
    "X-Requested-With" to "XMLHttpRequest"
)

private fun randomString(length: Int): String {
    val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
    return List(length) { chars.random() }.joinToString("")
}

// Store cookie a livello di file (per poterlo svuotare al logout)
private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

private val cookieJar = object : CookieJar {
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore[url.host] = cookies.toMutableList()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }
}

// Client HTTP con persistenza cookie e header anti-403
private val okHttpClient = OkHttpClient.Builder()
    .cookieJar(cookieJar)
    .addInterceptor(Interceptor { chain ->
        val request = chain.request()
        val url = request.url

        val builder = request.newBuilder()
        SPOOF_HEADERS.forEach { (key, value) ->
            builder.header(key, value)
        }

        // Se il dominio è di Spaggiari e non c'è già PHPSESSID, iniettane uno casuale
        if (url.host.contains("spaggiari.eu")) {
            val existingCookie = request.header("Cookie") ?: ""
            if (!existingCookie.contains("PHPSESSID")) {
                val sid = randomString(32)
                val newCookie = if (existingCookie.isNotBlank()) {
                    "$existingCookie; PHPSESSID=$sid; webrole=gen"
                } else {
                    "PHPSESSID=$sid; webrole=gen"
                }
                builder.header("Cookie", newCookie)
            }
        }

        chain.proceed(builder.build())
    })
    .build()

//Retrofit
private val authRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val authApi = authRetrofit.create(AuthApi::class.java)

// Cancella tutti i cookie di sessione (PHPSESSID, webidentity, webrole, ...)
fun clearSession() {
    cookieStore.clear()
}

// API
interface AuthApi {
    @FormUrlEncoded
    @POST("auth-p7/app/default/AuthApi4.php")
    suspend fun login(
        @Query("a") action: String = "aLoginPwd",
        @Field("uid") username: String,
        @Field("pwd") password: String
    ): Response<JsonObject>
}

// Risultato
data class LoginResult(
    val success: Boolean,
    val loggedIn: Boolean,
    val verified: Boolean,
    val actionRequested: String?,
    val errorMessage: String?,
    val accountId: Int?,
    val accountName: String?
)

//Funzione di login
suspend fun executeLogin(
    username: String,
    password: String
): LoginResult {
    return try {
        val response = authApi.login(
            username = username,
            password = password
        )

        if (!response.isSuccessful) {
            LoginResult(
                success = false,
                loggedIn = false,
                verified = false,
                actionRequested = null,
                errorMessage = "Errore HTTP ${response.code()}",
                accountId = null,
                accountName = null
            )
        } else {
            val json = response.body() ?: return LoginResult(
                success = false,
                loggedIn = false,
                verified = false,
                actionRequested = null,
                errorMessage = "Risposta vuota",
                accountId = null,
                accountName = null
            )

            val data = json.getAsJsonObject("data")
            val auth = data.getAsJsonObject("auth")

            val loggedIn = auth.get("loggedIn").asBoolean
            val verified = auth.get("verified").asBoolean
            val actionRequested = if (auth.has("actionRequested")) auth.get("actionRequested").asString else null
            val errors = if (auth.has("errors")) auth.getAsJsonArray("errors") else null

            val errorMessage = if (errors != null && errors.size() > 0) errors[0].asString else null

            val accountInfo = if (auth.has("accountInfo")) auth.getAsJsonObject("accountInfo") else null
            val accountId = if (accountInfo != null && accountInfo.has("id")) accountInfo.get("id").asInt else null
            val accountName = if (accountInfo != null) {
                val nome = if (accountInfo.has("nome")) accountInfo.get("nome").asString else ""
                val cognome = if (accountInfo.has("cognome")) accountInfo.get("cognome").asString else ""
                if (nome.isNotBlank() || cognome.isNotBlank()) "$nome $cognome".trim() else null
            } else null

            when {
                loggedIn -> LoginResult(
                    success = true,
                    loggedIn = true,
                    verified = verified,
                    actionRequested = actionRequested,
                    errorMessage = null,
                    accountId = accountId,
                    accountName = accountName
                )

                verified && !loggedIn -> LoginResult(
                    success = false,
                    loggedIn = false,
                    verified = true,
                    actionRequested = actionRequested,
                    errorMessage = "Più account trovati: scegline uno",
                    accountId = null,
                    accountName = null
                )

                actionRequested == "changePasswordDialog" -> LoginResult(
                    success = false,
                    loggedIn = false,
                    verified = verified,
                    actionRequested = actionRequested,
                    errorMessage = "Password scaduta",
                    accountId = null,
                    accountName = null
                )

                else -> LoginResult(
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
