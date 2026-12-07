package com.example.oscar

import java.io.Serializable

data class Filme(
    val id: String,
    val nome: String,
    val genero: String?,
    val foto: String?
) : Serializable
