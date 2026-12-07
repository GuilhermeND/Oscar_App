package com.example.oscar

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VotacaoApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: VotacaoApi

    @Before
    fun setUp() {
        servidor = MockWebServer()
        servidor.start()
        api = Retrofit.Builder()
            .baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VotacaoApi::class.java)
    }

    @After
    fun tearDown() {
        servidor.shutdown()
    }

    @Test
    fun confirmarVoto_enviaCookieECorpoJson() = runBlocking {
        servidor.enqueue(MockResponse().setResponseCode(201).setBody("""{"filmeId":"3","diretorId":"4"}"""))

        val resposta = api.confirmarVoto("JSESSIONID=abc", VotoRequest("3", "4", 42))

        val pedido = servidor.takeRequest()
        assertEquals("POST", pedido.method)
        assertEquals("/api/votos", pedido.path)
        assertEquals("JSESSIONID=abc", pedido.getHeader("Cookie"))
        assertEquals("""{"filmeId":"3","diretorId":"4","token":42}""", pedido.body.readUtf8())
        assertTrue(resposta.isSuccessful)
        assertEquals(VotoResponse("3", "4"), resposta.body())
    }

    @Test
    fun confirmarVoto_devolveMensagemDeErroDoServidor() = runBlocking {
        servidor.enqueue(MockResponse().setResponseCode(400).setBody("""{"mensagem":"Token de votação inválido."}"""))

        val resposta = api.confirmarVoto("JSESSIONID=abc", VotoRequest("3", "4", 7))

        assertEquals(400, resposta.code())
        val erro = Gson().fromJson(resposta.errorBody()?.string(), ErroApi::class.java)
        assertEquals("Token de votação inválido.", erro.mensagem)
    }

    @Test
    fun consultarVoto_retorna404QuandoAindaNaoVotou() = runBlocking {
        servidor.enqueue(MockResponse().setResponseCode(404).setBody("""{"mensagem":"Voto ainda não confirmado."}"""))

        val resposta = api.consultarVoto("JSESSIONID=abc")

        assertEquals("GET", servidor.takeRequest().method)
        assertEquals(404, resposta.code())
    }
}
