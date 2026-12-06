package com.example.oscar

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button

class FilmesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filmes)

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
        findViewById<View>(R.id.filme_exemplo).setOnClickListener {
            startActivity(Intent(this, DetalheFilmeActivity::class.java))
        }
    }
}
