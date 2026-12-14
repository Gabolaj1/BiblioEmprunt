// Package de la couche "data" (gestion des sources de données et des repositories)
package com.example.bibliotheque.data

// Imports nécessaires pour le contexte Android, la base Room, l'API Retrofit et Kotlinx Serialization
import android.content.Context
import com.example.bibliotheque.data.local.AppDatabase
import com.example.bibliotheque.data.remote.BooksApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Injection de dépendances manuelle : un seul endroit où l'on construit les dépôts.
 * Centralise la création des objets lourds (Room, Retrofit, API) et des repositories
 * afin de les partager proprement dans l'application (notamment via le ViewModel).
 */
class AppContainer(private val context: Context) {

    // Instance unique de la base de données Room, créée seulement au premier accès ("by lazy")
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(context) }

    // Configuration du parseur JSON (Kotlinx Serialization) :
    // - ignoreUnknownKeys = true : ignore les champs JSON inattendus sans faire planter le parsing
    // - coerceInputValues = true : utilise les valeurs par défaut si un champ JSON est null ou invalide
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    // Client HTTP Retrofit configuré avec l'URL de base de l'API et le convertisseur JSON
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    // Implémentation générée par Retrofit de l'interface BooksApi pour appeler les endpoints réseau
    private val booksApi: BooksApi by lazy { retrofit.create(BooksApi::class.java) }

    // Repository des livres : combine l'API distante (booksApi) et la base locale Room (bookDao)
    val booksRepository: BooksRepository by lazy { NetworkBooksRepository(booksApi, database.bookDao()) }

    // Repository des profils : gère le CRUD local des profils via ProfileDao
    val profileRepository: ProfileRepository by lazy { OfflineProfileRepository(database.profileDao()) }

    // Repository des emprunts : gère les emprunts et retours via LoanDao
    val loanRepository: LoanRepository by lazy { OfflineLoanRepository(database.loanDao()) }

    // Constante partagée contenant l'URL racine de l'API Google Books
    companion object {
        const val BASE_URL = "https://www.googleapis.com/books/v1/"
    }
}