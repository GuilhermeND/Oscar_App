package com.example.oscar

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class BoasVindasActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessao = ApiOscar.sessao
        if (sessao == null) {
            finish()
            return
        }
        setContentView(R.layout.activity_boas_vindas)
        findViewById<TextView>(R.id.token_votacao).text = getString(R.string.token_votacao, sessao.token)

        findViewById<Button>(R.id.botao_filmes).setOnClickListener {
            startActivity(Intent(this, FilmesActivity::class.java))
        }
        findViewById<Button>(R.id.botao_diretores).setOnClickListener {
            startActivity(Intent(this, DiretoresActivity::class.java))
        }
        findViewById<Button>(R.id.botao_confirmar_voto).setOnClickListener {
            startActivity(Intent(this, ConfirmarVotoActivity::class.java))
        }
        findViewById<Button>(R.id.botao_sair).setOnClickListener { finish() }
    }

    override fun onDestroy() {
        if (isFinishing) ApiOscar.sessao = null
        super.onDestroy()
    }
}
