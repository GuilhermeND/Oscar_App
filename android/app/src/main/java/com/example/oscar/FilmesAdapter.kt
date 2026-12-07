package com.example.oscar

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class FilmesAdapter(
    private val filmes: List<Filme>,
    private val context: Context,
    private val click: (Filme) -> Unit
) : RecyclerView.Adapter<FilmesAdapter.FilmeViewHolder>() {

    inner class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val poster = itemView.findViewById<ImageView>(R.id.poster_filme)
        private val nome = itemView.findViewById<TextView>(R.id.nome_filme)
        private val genero = itemView.findViewById<TextView>(R.id.genero_filme)

        fun bind(filme: Filme) {
            nome.text = filme.nome
            genero.text = filme.genero.orEmpty()
            carregarPoster(filme.foto, poster)
            itemView.setOnClickListener { click(filme) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        holder.bind(filmes[position])
    }

    override fun getItemCount(): Int {
        return filmes.size
    }
}

// O Picasso não aceita URL vazia, e o JSON da Academia pode vir com "foto": ""
fun carregarPoster(foto: String?, imagem: ImageView) {
    if (foto.isNullOrBlank()) {
        Picasso.get().cancelRequest(imagem)
        imagem.setImageResource(android.R.drawable.ic_menu_gallery)
        return
    }
    Picasso.get()
        .load(foto)
        .fit()
        .centerInside()
        .placeholder(android.R.drawable.ic_menu_gallery)
        .error(android.R.drawable.ic_menu_report_image)
        .into(imagem)
}
