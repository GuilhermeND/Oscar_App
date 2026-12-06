package com.example.oscar

import android.app.Activity
import android.os.Bundle
import android.widget.Button

class ConfirmarVotoActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmar_voto)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
    }
}
