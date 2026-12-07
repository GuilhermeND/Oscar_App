package com.example.oscar

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class DetalheFilmeActivity : Activity() {
    private val escopo = MainScope()

    companion object {
        const val EXTRA_FILME = "filme"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessao = ApiOscar.sessao
        val filme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_FILME, Filme::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_FILME) as? Filme
        }
        if (sessao == null || filme == null) {
            finish()
            return
        }
        setContentView(R.layout.activity_detalhe_filme)

        findViewById<TextView>(R.id.nome_filme).text = filme.nome
        findViewById<TextView>(R.id.genero_filme).text = filme.genero.orEmpty()
        carregarPoster(filme.foto, findViewById<ImageView>(R.id.poster_filme))

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }

        val botaoVotar = findViewById<Button>(R.id.botao_votar_filme)
        botaoVotar.isEnabled = false
        botaoVotar.setOnClickListener {
            VotoLocal.atual(sessao).filme = filme
            Toast.makeText(this, getString(R.string.voto_filme_registrado, filme.nome), Toast.LENGTH_SHORT).show()
            finish()
        }

        escopo.launch {
            val voto = VotoLocal.verificarConfirmacaoSePossivel(sessao)
            if (voto.confirmado) {
                botaoVotar.setText(R.string.voto_ja_confirmado)
            } else {
                botaoVotar.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }
}
