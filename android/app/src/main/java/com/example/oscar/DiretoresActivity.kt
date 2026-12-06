package com.example.oscar

import android.app.Activity
import android.os.Bundle
import android.widget.Button

class DiretoresActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diretores)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
    }
}
