package com.example.classeviva.api.grep

import com.example.classeviva.api.grep.restRetrofit
import com.example.classeviva.data.Homework
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

//API: compiti
interface HomeworkService {
    @GET("rest/w1/students/{studentId}/homeworks/index")
    suspend fun getHomeworks(
        @Path("studentId") studentId: String
    ): Response<ResponseBody>
}

val homeworkService = restRetrofit.create(HomeworkService::class.java)

//Recupera i compiti da /rest/w1/students/{studentId}/homeworks/index
suspend fun fetchHomeworks(studentId: String): List<Homework> {
    return try {
        val response = homeworkService.getHomeworks(studentId)
        if (!response.isSuccessful) {
            emptyList()
        } else {
            val body = response.body()
            if (body == null) {
                emptyList()
            } else {
                val json = JsonParser.parseString(body.string()).asJsonObject
                val items = json.getAsJsonArray("items")
                if (items == null) {
                    emptyList()
                } else {
                    items.mapNotNull { element ->
                        val obj = element.asJsonObject
                        val evtIdElem = obj.get("evtId")
                        val evtCodeElem = obj.get("evtCode")
                        val assignmentDateElem = obj.get("assignmentDate")
                        val expiryDateElem = obj.get("expiryDate")
                        val homeworkDescElem = obj.get("homeworkDesc")
                        val teacherNameElem = obj.get("teacherName")
                        val subjectIdElem = obj.get("subjectId")
                        val subjectDescElem = obj.get("subjectDesc")

                        if (evtIdElem == null || evtIdElem == JsonNull.INSTANCE ||
                            evtCodeElem == null || evtCodeElem == JsonNull.INSTANCE ||
                            homeworkDescElem == null || homeworkDescElem == JsonNull.INSTANCE ||
                            teacherNameElem == null || teacherNameElem == JsonNull.INSTANCE
                        ) {
                            return@mapNotNull null
                        }

                        Homework(
                            evtId = evtIdElem.getAsInt(),
                            evtCode = evtCodeElem.getAsString(),
                            evtDatetimeBegin = if (assignmentDateElem != null && assignmentDateElem != JsonNull.INSTANCE) assignmentDateElem.getAsString() else "",
                            evtDatetimeEnd = if (expiryDateElem != null && expiryDateElem != JsonNull.INSTANCE) expiryDateElem.getAsString() else "",
                            isFullDay = false,
                            notes = homeworkDescElem.getAsString(),
                            authorName = teacherNameElem.getAsString(),
                            classDesc = "",
                            subjectId = if (subjectIdElem != null && subjectIdElem != JsonNull.INSTANCE) subjectIdElem.getAsInt() else null,
                            subjectDesc = if (subjectDescElem != null && subjectDescElem != JsonNull.INSTANCE) subjectDescElem.getAsString() else null,
                            homeworkId = null
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        emptyList()
    }
}
