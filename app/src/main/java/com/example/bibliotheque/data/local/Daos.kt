// Package de la couche d'accès aux données locales (Room)
package com.example.bibliotheque.data.local

// Imports des annotations Room et des requêtes SQL
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
// Flow permet d'observer automatiquement les changements de la base en temps réel
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) pour la table "profiles" :
 * définit les opérations CRUD (Créer, Lire, Modifier, Supprimer) sur les profils.
 */
@Dao
interface ProfileDao {
    // Ajoute un profil ; si l'id existe déjà, remplace l'enregistrement existant (REPLACE)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ProfileEntity)

    // Met à jour un profil existant selon sa clé primaire
    @Update
    suspend fun update(profile: ProfileEntity)

    // Supprime un profil donné de la table
    @Delete
    suspend fun delete(profile: ProfileEntity)

    // Retourne tous les profils triés par nom alphabétique (sans tenir compte des majuscules/minuscules)
    // sous forme de Flow (mis à jour automatiquement quand les données changent)
    @Query("SELECT * FROM profiles ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): Flow<List<ProfileEntity>>

    // Récupère un profil précis par son identifiant (ou null s'il n'existe pas), observé via Flow
    @Query("SELECT * FROM profiles WHERE id = :id")
    fun getById(id: Int): Flow<ProfileEntity?>
}

/**
 * DAO pour la table "loans" : gère les emprunts et les jointures avec les profils.
 */
@Dao
interface LoanDao {
    // Crée un nouvel emprunt dans la table "loans"
    @Insert
    suspend fun insert(loan: LoanEntity)

    // Modifie un emprunt (par exemple pour marquer returned = 1 / true)
    @Update
    suspend fun update(loan: LoanEntity)

    // Supprime un emprunt de la table
    @Delete
    suspend fun delete(loan: LoanEntity)

    // Jointure entre "loans" et "profiles" pour obtenir les champs de l'emprunt + le nom de l'emprunteur,
    // triés d'abord par non-retournés (returned ASC) puis par date d'échéance (dueDate ASC)
    @Query(
        """
        SELECT loans.*, profiles.name AS borrowerName
        FROM loans INNER JOIN profiles ON profiles.id = loans.profileId
        ORDER BY loans.returned ASC, loans.dueDate ASC
        """
    )
    fun getAllWithBorrower(): Flow<List<LoanWithBorrower>>

    // Compte combien d'emprunts actifs (non retournés : returned = 0) existent pour un livre donné
    @Query("SELECT COUNT(*) FROM loans WHERE bookId = :bookId AND returned = 0")
    fun countActive(bookId: String): Flow<Int>
}

/**
 * DAO pour la table "local_books" : gère les livres enregistrés ou ajoutés localement.
 */
@Dao
interface BookDao {
    // Récupère tous les livres locaux en une seule fois (fonction suspend, pas un Flow)
    @Query("SELECT * FROM local_books")
    suspend fun getAll(): List<BookEntity>

    // Récupère un livre local précis par son id (ou null s'il n'est pas en base)
    @Query("SELECT * FROM local_books WHERE id = :id")
    suspend fun getById(id: String): BookEntity?

    // Insère un livre local ou remplace s'il existe déjà avec le même id
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntity)

    // Supprime un livre local à partir de son identifiant id
    @Query("DELETE FROM local_books WHERE id = :id")
    suspend fun delete(id: String)
}