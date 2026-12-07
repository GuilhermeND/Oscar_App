package com.example.oscar

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiretoresActivity : Activity() {
    private val escopo = MainScope()

    private lateinit var sessao: Sessao
    private lateinit var progresso: ProgressBar
    private lateinit var mensagem: TextView
    private lateinit var grupoDiretores: RadioGroup
    private lateinit var botaoVotar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessao = ApiOscar.sessao ?: run {
            finish()
            return
        }
        setContentView(R.layout.activity_diretores)

        progresso = findViewById(R.id.progresso_diretores)
        mensagem = findViewById(R.id.mensagem_diretores)
        grupoDiretores = findViewById(R.id.diretores)
        botaoVotar = findViewById(R.id.botao_votar_diretor)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
        botaoVotar.setOnClickListener { votar() }
        carregarDiretores()
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }

    private fun carregarDiretores() {
        escopo.launch {
            progresso.visibility = View.VISIBLE
            try {
                val diretores = withContext(Dispatchers.IO) {
                    Servicos.academia.getDiretores()
                }.filter { !it.id.isNullOrBlank() && !it.nome.isNullOrBlank() }
                val voto = VotoLocal.verificarConfirmacaoSePossivel(sessao)

                if (diretores.isEmpty()) {
                    mostrarMensagem(getString(R.string.nenhum_diretor))
                    return@launch
                }
                for (diretor in diretores) {
                    val opcao = RadioButton(this@DiretoresActivity)
                    opcao.id = View.generateViewId()
                    opcao.text = diretor.nome
                    opcao.tag = diretor
                    opcao.isEnabled = !voto.confirmado
                    grupoDiretores.addView(opcao)
                    if (diretor.id == voto.diretor?.id) {
                        grupoDiretores.check(opcao.id)
                    }
                }

                if (voto.confirmado) {
                    botaoVotar.setText(R.string.voto_ja_confirmado)
                } else {
                    botaoVotar.isEnabled = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DiretoresActivity", "Erro ao buscar os diretores", e)
                mostrarMensagem(getString(R.string.erro_diretores))
            } finally {
                progresso.visibility = View.GONE
            }
        }
    }

    private fun votar() {
        val selecionado = grupoDiretores.findViewById<RadioButton>(grupoDiretores.checkedRadioButtonId)
        if (selecionado == null) {
            Toast.makeText(this, R.string.escolha_diretor, Toast.LENGTH_SHORT).show()
            return
        }
        val diretor = selecionado.tag as Diretor
        VotoLocal.atual(sessao).diretor = diretor
        Toast.makeText(this, getString(R.string.voto_diretor_registrado, diretor.nome), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun mostrarMensagem(texto: String) {
        mensagem.text = texto
        mensagem.visibility = View.VISIBLE
    }
}
