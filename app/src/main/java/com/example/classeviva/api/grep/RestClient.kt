package com.example.classeviva.api.grep

import com.example.classeviva.api.okHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// --- Retrofit per chiamate REST successive al login (whoami, homeworks, agenda, ...) ---
val restRetrofit = Retrofit.Builder()
    .baseUrl("https://web.spaggiari.eu/")
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create())
    .build()
