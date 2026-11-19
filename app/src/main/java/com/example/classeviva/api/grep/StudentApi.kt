package com.example.classeviva.api.grep

import com.example.classeviva.api.grep.restRetrofit
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET

//API: whoami
interface WhoamiService {
    @GET("rest/w1/misc/whoami")
    suspend fun whoami(): Response<ResponseBody>
}

val whoamiService = restRetrofit.create(WhoamiService::class.java)

//ecupera l'id studente da /rest/w1/misc/whoami.

suspend fun fetchStudentId(): String? {
    return try {
        val response = whoamiService.whoami()
        if (!response.isSuccessful) {
            null
        } else {
            val body = response.body()
            if (body == null) {
                null
            } else {
                val json = JsonParser.parseString(body.string()).asJsonObject
                val idElem = json.get("id")
                if (idElem != null && idElem != JsonNull.INSTANCE) {
                    idElem.getAsString()
                } else {
                    null
                }
            }
        }
    } catch (e: Exception) {
        null
    }
}
