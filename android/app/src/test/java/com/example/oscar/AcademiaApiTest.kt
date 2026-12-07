package com.example.oscar

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AcademiaApiTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: AcademiaApi

    @Before
    fun setUp() {
        servidor = MockWebServer()
        servidor.start()
        api = Retrofit.Builder()
            .baseUrl(servidor.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AcademiaApi::class.java)
    }

    @After
    fun tearDown() {
        servidor.shutdown()
    }

    @Test
    fun getFilmes_leTodosOsFilmesDoJson() = runBlocking {
        servidor.enqueue(
            MockResponse().setBody(
                """
                [
                  {"id": "1", "nome": "Piratas do Caribe", "genero": "Aventura", "foto": "http://200.236.3.97/imagens/piratas.png"},
                  {"id": "3", "nome": "La La Land", "genero": "Musical", "foto": "http://200.236.3.97/imagens/lalaland.png"},
                  {"id": "4", "nome": "Vingadores", "genero": "Ação", "foto": ""}
                ]
                """.trimIndent()
            )
        )

        val filmes = api.getFilmes()

        assertEquals("/filme.json", servidor.takeRequest().path)
        assertEquals(3, filmes.size)
        assertEquals(Filme("3", "La La Land", "Musical", "http://200.236.3.97/imagens/lalaland.png"), filmes[1])
        assertEquals("", filmes[2].foto)
    }

    @Test
    fun getDiretores_aceitaQualquerQuantidade() = runBlocking {
        val itens = (1..7).joinToString(",") { """{"id": "$it", "nome": "Diretor $it"}""" }
        servidor.enqueue(MockResponse().setBody("[$itens]"))

        val diretores = api.getDiretores()

        assertEquals("/diretor.json", servidor.takeRequest().path)
        assertEquals(7, diretores.size)
        assertEquals(Diretor("7", "Diretor 7"), diretores.last())
    }

    @Test
    fun getFilmes_listaVazia() = runBlocking {
        servidor.enqueue(MockResponse().setBody("[]"))
        assertEquals(0, api.getFilmes().size)
    }
}
