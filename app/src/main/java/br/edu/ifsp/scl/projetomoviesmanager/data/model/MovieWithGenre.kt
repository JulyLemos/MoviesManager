package br.edu.ifsp.scl.projetomoviesmanager.data.model

import androidx.room.Embedded

/** Resultado do JOIN entre movie_table e genre_table. */
data class MovieWithGenre(
    @Embedded val movie: Movie,
    val genreName: String
)