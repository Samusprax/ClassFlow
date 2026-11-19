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

//API: agenda
interface AgendaService {
    @GET("rest/w1/students/{studentId}/agendav2/all/{dateFrom}/{dateTo}")
    suspend fun getAgenda(
        @Path("studentId") studentId: String,
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<ResponseBody>
}

val agendaService = restRetrofit.create(AgendaService::class.java)

//Recupera gli eventi dell'agenda da rest/w1/students/{studentId}/agendav2/all/{dateFrom}/{dateTo}

suspend fun fetchAgenda(studentId: String, dateFrom: String, dateTo: String): List<Homework> {
    return try {
        val response = agendaService.getAgenda(studentId, dateFrom, dateTo)
        if (!response.isSuccessful) {
            emptyList()
        } else {
            val body = response.body()
            if (body == null) {
                emptyList()
            } else {
                val json = JsonParser.parseString(body.string()).asJsonObject
                val items = json.getAsJsonArray("agenda")
                if (items == null) {
                    emptyList()
                } else {
                    items.mapNotNull { element ->
                        val obj = element.asJsonObject
                        val evtIdElem = obj.get("evtId")
                        val evtCodeElem = obj.get("evtCode")
                        val beginElem = obj.get("evtDatetimeBegin")
                        val endElem = obj.get("evtDatetimeEnd")
                        val notesElem = obj.get("notes")
                        val authorNameElem = obj.get("authorName")
                        val classDescElem = obj.get("classDesc")
                        val subjectIdElem = obj.get("subjectId")
                        val subjectDescElem = obj.get("subjectDesc")
                        val homeworkIdElem = obj.get("homeworkId")

                        if (evtIdElem == null || evtIdElem == JsonNull.INSTANCE ||
                            evtCodeElem == null || evtCodeElem == JsonNull.INSTANCE
                        ) {
                            return@mapNotNull null
                        }

                        Homework(
                            evtId = evtIdElem.getAsInt(),
                            evtCode = evtCodeElem.getAsString(),
                            evtDatetimeBegin = if (beginElem != null && beginElem != JsonNull.INSTANCE) beginElem.getAsString() else "",
                            evtDatetimeEnd = if (endElem != null && endElem != JsonNull.INSTANCE) endElem.getAsString() else "",
                            isFullDay = if (obj.has("isFullDay")) obj.get("isFullDay").getAsBoolean() else false,
                            notes = if (notesElem != null && notesElem != JsonNull.INSTANCE) notesElem.getAsString() else "",
                            authorName = if (authorNameElem != null && authorNameElem != JsonNull.INSTANCE) authorNameElem.getAsString() else "",
                            classDesc = if (classDescElem != null && classDescElem != JsonNull.INSTANCE) classDescElem.getAsString() else "",
                            subjectId = if (subjectIdElem != null && subjectIdElem != JsonNull.INSTANCE) subjectIdElem.getAsInt() else null,
                            subjectDesc = if (subjectDescElem != null && subjectDescElem != JsonNull.INSTANCE) subjectDescElem.getAsString() else null,
                            homeworkId = if (homeworkIdElem != null && homeworkIdElem != JsonNull.INSTANCE) homeworkIdElem.getAsInt() else null
                        )
                    }
                }
            }
        }
    } catch (e: Exception) {
        emptyList()
    }
}
