// Package de la couche d'accès aux données locales (Room)
package com.example.bibliotheque.data.local

// Imports nécessaires pour obtenir le contexte Android et configurer la base Room
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Déclaration de la base de données SQLite gérée par Room :
 * - entities : regroupe les 3 tables de l'application (profils, emprunts, livres locaux)
 * - version = 3 : numéro de version du schéma (à incrémenter quand on modifie les tables)
 * - exportSchema = false : évite d'exporter le schéma JSON dans un dossier dédié
 */
@Database(entities = [ProfileEntity::class, LoanEntity::class, BookEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Expose les DAO (objets d'accès aux données) pour interagir avec chaque table
    abstract fun profileDao(): ProfileDao
    abstract fun loanDao(): LoanDao
    abstract fun bookDao(): BookDao

    // Companion object pour implémenter le motif Singleton (une seule instance de la base dans l'app)
    companion object {
        // @Volatile garantit que les changements de la référence "instance" sont visibles par tous les threads
        @Volatile
        private var instance: AppDatabase? = null

        // Retourne l'instance unique de AppDatabase, ou la crée si elle n'existe pas encore
        fun getDatabase(context: Context): AppDatabase =
            // Première vérification sans verrouillage pour de meilleures performances
            instance ?: synchronized(this) {
                // Bloc synchronisé : un seul thread à la fois peut créer l'instance
                instance ?: Room.databaseBuilder(
                    context.applicationContext, // Utilise le contexte global de l'application (évite les fuites mémoire)
                    AppDatabase::class.java,    // Classe de base de données Room
                    "bibliotheque.db"           // Nom du fichier SQLite sur l'appareil
                )
                    // Si la version change sans migration manuelle, recrée la base (efface les anciennes données)
                    .fallbackToDestructiveMigration()
                    .build()
                    // Stocke l'instance créée dans la variable "instance"
                    .also { instance = it }
            }
    }
}