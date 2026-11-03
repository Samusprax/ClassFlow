package com.example.classeviva.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query


data class LoginResponse(
    val time: String,
    val data: LoginData,
    val error: List<Any>,
    val api: ApiInfo
)

data class LoginData(
    val auth: AuthInfo,
    val pfolio: Boolean
)

data class AuthInfo(
    val verified: Boolean,
    val loggedIn: Boolean,
    val actionRequested: String?,
    val hints: List<Any>,
    val errors: List<Any>,
    val accountInfo: AccountInfo?,
    val redirects: List<Any>,
    val aMode: String?,
    val mMode: String?,
    val errCod: List<Any>
)

data class AccountInfo(
    val type: String,
    val id: Int,
    val cognome: String,
    val nome: String,
    val cid: String
)

data class ApiInfo(
    val env: String,
    val AuthSpa: AuthSpaInfo
)

data class AuthSpaInfo(
    val version: String
)


interface AuthService {
    @FormUrlEncoded
    @POST("auth-p7/app/default/AuthApi4.php")
    suspend fun login(
        @Query("a") action: String = "aLoginPwd",
        @Field("uid") uid: String,
        @Field("pwd") pwd: String,
        @Field("cid") cid: String = "",
        @Field("pin") pin: String = "",
        @Field("target") target: String = ""
    ): Response<LoginResponse>
}

private val cookieJar = object : CookieJar {
    private val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore[url.host] = cookies.toMutableList()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }
}

private val okHttpClient = OkHttpClient.Builder()
    .cookieJar(cookieJar)
    .build()

private val retrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

private val authService = retrofit.create(AuthService::class.java)


suspend fun executeLogin(
    username: String,
    password: String,
    schoolCode: String = "",
    pin: String = ""
): String? {
    return withContext(Dispatchers.IO) {
        return@withContext try {
            val response = authService.login(
                uid = username,
                pwd = password,
                cid = schoolCode,
                pin = pin
            )

            if (!response.isSuccessful) {
                null
            } else {
                val body = response.body() ?: return@withContext null
                val auth = body.data.auth

                when {
                    auth.loggedIn -> {
                        "ok"
                    }

                    auth.verified && !auth.loggedIn -> {
                        null
                    }

                    auth.actionRequested == "changePasswordDialog" -> {
                        // Password scaduta
                        null
                    }

                    else -> null
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
