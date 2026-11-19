package com.example.classeviva.api

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// Retrofit per le chiamate REST tipizzate (whoami, agenda, voti).
// Il client HTTP e la gestione dei cookie sono condivisi in HttpClient.kt.
val apiRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/rest/w1/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val classeVivaApi = apiRetrofit.create(ClasseVivaApi::class.java)

// data

data class WhoAmI(
    val id: String? = null,
    val account_type: String? = null,
    val sede_codice: String? = null,
    val anno_scol: String? = null,
    val cognome: String? = null,
    val nome: String? = null,
    val classe_ident: String? = null,
    val classe_desc: String? = null,
    val data_nascita: String? = null,
    val codice_fisc: String? = null,
    val email: String? = null,
    val schoolpass: String? = null,
)

data class AgendaResponse(
    val agenda: List<Agenda> = emptyList()
)

data class Agenda(
    val evtId: Int? = null,
    val evtCode: String? = null,
    val evtDatetimeBegin: String? = null,
    val evtDatetimeEnd: String? = null,
    val isFullDay: Boolean? = null,
    val notes: String? = null,
    val authorName: String? = null,
    val classDesc: String? = null,
    val subjectId: Int? = null,
    val subjectDesc: String? = null,
    val homeworkId: Int? = null
)

data class GradeResponse(
    val grade: List<Grade> = emptyList()
)

data class Grade(
    val subjectId: Int? = null,
    val subjectDesc: String? = null,
    val evtDate: String? = null,
    val decimalValue: Double? = null,
    val displayValue: String? = null,
    val periodPos: Int? = null,
    val periodDesc: String? = null,
    val componentPos: Int? = null,
    val teacherName: String? = null,
    val noAverage: Boolean? = null
)

// interfacce

interface ClasseVivaApi {
    @GET("misc/whoami")
    suspend fun whoAmI(): Response<WhoAmI>

    @GET("students/{studentId}/agendav2/all/{dateFrom}/{dateTo}")
    suspend fun agenda(
        @Path("studentId") studentId: Int,
        @Path("dateFrom") dateFrom: String,
        @Path("dateTo") dateTo: String
    ): Response<AgendaResponse>

    @GET("students/{studentId}/grades26")
    suspend fun grades(
        @Path("studentId") studentId: Int
    ): Response<GradeResponse>
}

// funzioni

suspend fun whoAmI(): WhoAmI {
    val response = classeVivaApi.whoAmI()

    if (!response.isSuccessful) {
        throw Exception("whoAmI request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("whoAmI returned an empty response")

    return result
}

suspend fun agenda(studentId: Int, dateFrom: String, dateTo: String): List<Agenda> {
    val response = classeVivaApi.agenda(studentId, dateFrom, dateTo)

    if (!response.isSuccessful) {
        throw Exception("Agenda request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("Agenda request returned an empty response")

    return result.agenda
}

suspend fun grades(studentId: Int): List<Grade> {
    val response = classeVivaApi.grades(studentId)

    if (!response.isSuccessful) {
        throw Exception("Grades request failed: HTTP ${response.code()}")
    }

    val result = response.body()
        ?: throw Exception("Grades request returned an empty response")

    return result.grade
}
