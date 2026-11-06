package com.example.classeviva.data

data class Homework(
    val evtId: Int,
    val evtCode: String,
    val evtDatetimeBegin: String,
    val evtDatetimeEnd: String,
    val isFullDay: Boolean,
    val notes: String,
    val authorName: String,
    val classDesc: String,
    val subjectId: Int?,
    val subjectDesc: String?,
    val homeworkId: Int?
)
