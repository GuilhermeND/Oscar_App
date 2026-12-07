package com.example.oscar

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FilmesActivity : Activity() {
    private val escopo = MainScope()

    private lateinit var progresso: ProgressBar
    private lateinit var mensagem: TextView
    private lateinit var lista: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ApiOscar.sessao == null) {
            finish()
            return
        }
        setContentView(R.layout.activity_filmes)

        progresso = findViewById(R.id.progresso_filmes)
        mensagem = findViewById(R.id.mensagem_filmes)
        lista = findViewById(R.id.lista_filmes)
        lista.layoutManager = LinearLayoutManager(this)
        lista.addItemDecoration(DividerItemDecoration(this, LinearLayoutManager.VERTICAL))

        findViewById<Button>(R.id.botao_voltar).setOnClickListener { finish() }
        carregarFilmes()
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }

    private fun carregarFilmes() {
        escopo.launch {
            progresso.visibility = View.VISIBLE
            mensagem.visibility = View.GONE
            try {
                val filmes = withContext(Dispatchers.IO) {
                    Servicos.academia.getFilmes()
                }.filter { !it.id.isNullOrBlank() && !it.nome.isNullOrBlank() }

                if (filmes.isEmpty()) {
                    mostrarMensagem(getString(R.string.nenhum_filme))
                }
                lista.adapter = FilmesAdapter(filmes, this@FilmesActivity) { filme ->
                    val intent = Intent(this@FilmesActivity, DetalheFilmeActivity::class.java)
                    intent.putExtra(DetalheFilmeActivity.EXTRA_FILME, filme)
                    startActivity(intent)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FilmesActivity", "Erro ao buscar os filmes", e)
                mostrarMensagem(getString(R.string.erro_filmes))
            } finally {
                progresso.visibility = View.GONE
            }
        }
    }

    private fun mostrarMensagem(texto: String) {
        mensagem.text = texto
        mensagem.visibility = View.VISIBLE
    }
}
