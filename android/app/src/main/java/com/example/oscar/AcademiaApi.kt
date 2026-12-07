package com.example.oscar

import retrofit2.http.GET

interface AcademiaApi {

    @GET("filme.json")
    suspend fun getFilmes(): List<Filme>

    @GET("diretor.json")
    suspend fun getDiretores(): List<Diretor>
}
