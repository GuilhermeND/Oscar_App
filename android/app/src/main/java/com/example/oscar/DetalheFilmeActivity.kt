package com.example.oscar

import android.app.Activity
import android.os.Bundle
import android.widget.Button

class DetalheFilmeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe_filme)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
    }
}
