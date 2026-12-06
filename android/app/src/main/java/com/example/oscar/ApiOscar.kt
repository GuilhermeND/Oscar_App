package com.example.oscar

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

data class Sessao(val token: Int, val cookie: String)

object ApiOscar {
    var sessao: Sessao? = null

    suspend fun entrar(login: String, senha: String): Sessao? = withContext(Dispatchers.IO) {
        val conexao = URL("http://10.0.2.2:8080/api/auth/login")
            .openConnection() as HttpURLConnection

        try {
            conexao.requestMethod = "POST"
            conexao.connectTimeout = 5_000
            conexao.readTimeout = 5_000
            conexao.instanceFollowRedirects = false
            conexao.setRequestProperty("Content-Type", "application/json")
            conexao.doOutput = true

            val pedido = JSONObject().put("login", login).put("senha", senha)
            conexao.outputStream.use { it.write(pedido.toString().toByteArray()) }

            when (conexao.responseCode) {
                HttpURLConnection.HTTP_BAD_REQUEST, HttpURLConnection.HTTP_UNAUTHORIZED ->
                    return@withContext null
                HttpURLConnection.HTTP_OK -> Unit
                else -> throw IOException("Login HTTP ${conexao.responseCode}")
            }

            val resposta = conexao.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            val cookie = conexao.headerFields.entries
                .firstOrNull { "Set-Cookie".equals(it.key, ignoreCase = true) }
                ?.value?.firstOrNull { it.startsWith("JSESSIONID=") }
                ?.substringBefore(';') ?: throw IOException("Resposta sem cookie de sessão")
            Sessao(resposta.getInt("token"), cookie)
        } catch (erro: JSONException) {
            throw IOException(erro)
        } finally {
            conexao.disconnect()
        }
    }
}
