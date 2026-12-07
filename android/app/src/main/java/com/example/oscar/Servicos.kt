package com.example.oscar

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Servicos {

    val academia: AcademiaApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://200.236.3.97/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AcademiaApi::class.java)
    }

    val votacao: VotacaoApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VotacaoApi::class.java)
    }
}
