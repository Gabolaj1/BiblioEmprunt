// Package de la couche "data" (gestion des données et abstraction des sources)
package com.example.bibliotheque.data

// Imports du DAO Room des profils, de l'entité ProfileEntity et de Flow pour l'observation réactive
import com.example.bibliotheque.data.local.ProfileDao
import com.example.bibliotheque.data.local.ProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Interface (contrat) du dépôt des profils : définit les opérations CRUD et de lecture
 * disponibles pour le ViewModel, sans exposer l'implémentation sous-jacente (Room).
 */
interface ProfileRepository {
    // Observe en temps réel la liste complète des profils sous forme de Flow
    fun getAll(): Flow<List<ProfileEntity>>

    // Observe en temps réel un profil précis selon son identifiant id (ou null s'il est introuvable)
    fun getById(id: Int): Flow<ProfileEntity?>

    // Ajoute (ou remplace) un profil dans le dépôt de façon asynchrone ("suspend")
    suspend fun insert(profile: ProfileEntity)

    // Met à jour un profil existant de façon asynchrone
    suspend fun update(profile: ProfileEntity)

    // Supprime un profil de façon asynchrone
    suspend fun delete(profile: ProfileEntity)
}

/**
 * Implémentation locale (Room) de ProfileRepository : délègue directement
 * chaque opération à ProfileDao pour persister les profils dans SQLite.
 */
class OfflineProfileRepository(private val dao: ProfileDao) : ProfileRepository {
    // Retourne le flux de tous les profils depuis Room
    override fun getAll(): Flow<List<ProfileEntity>> = dao.getAll()

    // Retourne le flux d'un profil par son id depuis Room
    override fun getById(id: Int): Flow<ProfileEntity?> = dao.getById(id)

    // Insère le profil dans Room via ProfileDao
    override suspend fun insert(profile: ProfileEntity) = dao.insert(profile)

    // Met à jour le profil dans Room via ProfileDao
    override suspend fun update(profile: ProfileEntity) = dao.update(profile)

    // Supprime le profil dans Room via ProfileDao
    override suspend fun delete(profile: ProfileEntity) = dao.delete(profile)
}