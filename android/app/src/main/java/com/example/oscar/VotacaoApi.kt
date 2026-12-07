package com.example.oscar

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class VotoRequest(val filmeId: String, val diretorId: String, val token: Int)

data class VotoResponse(val filmeId: String, val diretorId: String)

data class ErroApi(val mensagem: String?)

// O servidor identifica o usuário pelo cookie de sessão recebido no login
interface VotacaoApi {

    @POST("api/votos")
    suspend fun confirmarVoto(@Header("Cookie") cookie: String, @Body voto: VotoRequest): Response<VotoResponse>

    @GET("api/votos")
    suspend fun consultarVoto(@Header("Cookie") cookie: String): Response<VotoResponse>
}
