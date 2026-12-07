package com.example.oscar

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response

class ConfirmarVotoActivity : Activity() {
    private val escopo = MainScope()

    private lateinit var sessao: Sessao
    private lateinit var textoFilme: TextView
    private lateinit var textoDiretor: TextView
    private lateinit var campoToken: EditText
    private lateinit var botaoConfirmar: Button
    private lateinit var progresso: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessao = ApiOscar.sessao ?: run {
            finish()
            return
        }
        setContentView(R.layout.activity_confirmar_voto)

        textoFilme = findViewById(R.id.voto_filme)
        textoDiretor = findViewById(R.id.voto_diretor)
        campoToken = findViewById(R.id.campo_token)
        botaoConfirmar = findViewById(R.id.botao_enviar_voto)
        progresso = findViewById(R.id.progresso_confirmacao)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
        botaoConfirmar.setOnClickListener { confirmar() }
        botaoConfirmar.isEnabled = false
        carregarVoto()
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }

    private fun carregarVoto() {
        escopo.launch {
            progresso.visibility = View.VISIBLE
            try {
                VotoLocal.verificarConfirmacao(sessao)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ConfirmarVotoActivity", "Erro ao consultar o voto", e)
                Toast.makeText(this@ConfirmarVotoActivity, R.string.erro_consulta_voto, Toast.LENGTH_SHORT).show()
            } finally {
                progresso.visibility = View.GONE
                mostrarVoto()
            }
        }
    }

    private fun mostrarVoto() {
        val voto = VotoLocal.atual(sessao)
        textoFilme.text = voto.filme?.let { getString(R.string.filme_votado, it.nome) }
            ?: getString(R.string.filme_nao_escolhido)
        textoDiretor.text = voto.diretor?.let { getString(R.string.diretor_votado, it.nome) }
            ?: getString(R.string.diretor_nao_escolhido)

        if (voto.confirmado) {
            campoToken.isEnabled = false
            botaoConfirmar.isEnabled = false
            botaoConfirmar.setText(R.string.voto_ja_confirmado)
        } else {
            botaoConfirmar.isEnabled = true
        }
    }

    private fun confirmar() {
        val voto = VotoLocal.atual(sessao)
        val filme = voto.filme
        val diretor = voto.diretor
        if (filme == null || diretor == null) {
            Toast.makeText(this, R.string.escolha_filme_e_diretor, Toast.LENGTH_SHORT).show()
            return
        }

        val textoToken = campoToken.text.toString().trim()
        if (textoToken.isEmpty()) {
            campoToken.error = getString(R.string.informe_token)
            campoToken.requestFocus()
            return
        }
        val token = textoToken.toIntOrNull()
        if (token == null || token !in 0..100) {
            campoToken.error = getString(R.string.token_invalido)
            campoToken.requestFocus()
            return
        }

        enviarVoto(voto, VotoRequest(filme.id, diretor.id, token))
    }

    private fun enviarVoto(voto: Voto, pedido: VotoRequest) {
        escopo.launch {
            progresso.visibility = View.VISIBLE
            botaoConfirmar.isEnabled = false
            try {
                val resposta = withContext(Dispatchers.IO) {
                    Servicos.votacao.confirmarVoto(sessao.cookie, pedido)
                }
                when {
                    resposta.isSuccessful -> {
                        voto.confirmado = true
                        voto.verificado = true
                        mostrarAlerta(R.string.voto_confirmado_titulo, getString(R.string.voto_confirmado_mensagem))
                    }
                    resposta.code() == 409 -> {
                        // O servidor já tem um voto deste usuário; busca o voto registrado para exibir bloqueado
                        voto.verificado = false
                        VotoLocal.verificarConfirmacaoSePossivel(sessao)
                        mostrarAlerta(R.string.falha_voto_titulo, mensagemDeErro(resposta))
                    }
                    else -> mostrarAlerta(R.string.falha_voto_titulo, mensagemDeErro(resposta))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ConfirmarVotoActivity", "Erro ao confirmar o voto", e)
                mostrarAlerta(R.string.falha_voto_titulo, getString(R.string.erro_envio_voto))
            } finally {
                progresso.visibility = View.GONE
                mostrarVoto()
            }
        }
    }

    private fun mensagemDeErro(resposta: Response<*>): String {
        val corpo = resposta.errorBody()?.string()
        val mensagem = try {
            Gson().fromJson(corpo, ErroApi::class.java)?.mensagem
        } catch (e: Exception) {
            null
        }
        return if (mensagem.isNullOrBlank()) getString(R.string.erro_envio_voto) else mensagem
    }

    private fun mostrarAlerta(titulo: Int, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
