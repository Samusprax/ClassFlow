package com.example.classeviva.api

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import kotlin.random.Random

// Header che imitano un browser reale per evitare il blocco Akamai/WAF (403)
val SPOOF_HEADERS = mapOf(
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

//Store cookie a livello di file
val cookieStore = mutableMapOf<String, MutableList<Cookie>>()

val cookieJar = object : CookieJar {
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        cookieStore[url.host] = cookies.toMutableList()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        return cookieStore[url.host] ?: emptyList()
    }
}

//HTTP con persistenza cookie e header anti-403
val okHttpClient = OkHttpClient.Builder()
    .cookieJar(cookieJar)
    .addInterceptor(
        okhttp3.Interceptor { chain ->
            val request = chain.request()
            val url = request.url

            val builder = request.newBuilder()
            SPOOF_HEADERS.forEach { (key, value) ->
                builder.header(key, value)
            }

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
        }
    )
    .build()

// Cancella tutti i cookie di sessione (PHPSESSID, webidentity, webrole, ...)
fun clearSession() {
    cookieStore.clear()
}
