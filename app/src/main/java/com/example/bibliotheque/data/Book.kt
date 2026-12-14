package com.example.bibliotheque.data

/** Modèle de livre utilisé par l'interface (indépendant du format de l'API). */
data class Book(
    val id: String,
    val title: String,
    val authors: String,
    val description: String,
    val thumbnailUrl: String?,
    val publishedDate: String?,
    val pageCount: Int?
)
