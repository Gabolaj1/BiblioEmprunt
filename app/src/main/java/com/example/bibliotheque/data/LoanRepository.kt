// Package de la couche "data" (gestion des opérations liées aux données)
package com.example.bibliotheque.data

// Imports du DAO Room des emprunts, des entités/jointures et de Flow pour l'observation réactive
import com.example.bibliotheque.data.local.LoanDao
import com.example.bibliotheque.data.local.LoanEntity
import com.example.bibliotheque.data.local.LoanWithBorrower
import kotlinx.coroutines.flow.Flow

/**
 * Interface (contrat) du dépôt des emprunts : définit les opérations métier
 * disponibles pour le ViewModel (consulter les emprunts, vérifier la disponibilité d'un livre,
 * emprunter, rendre ou supprimer un emprunt).
 */
interface LoanRepository {
    // Retourne un flux réactif de tous les emprunts accompagnés du nom de l'emprunteur
    fun getAll(): Flow<List<LoanWithBorrower>>

    /** Nombre d'emprunts non rendus pour ce livre (0 = disponible). */
    fun activeCount(bookId: String): Flow<Int>

    // Enregistre un nouvel emprunt pour un profil donné et un livre donné, avec une durée par défaut de 14 jours
    suspend fun borrow(profileId: Int, book: Book, days: Int = DEFAULT_LOAN_DAYS)

    // Marque un emprunt comme retourné
    suspend fun giveBack(loan: LoanEntity)

    // Supprime définitivement un emprunt de la base locale
    suspend fun delete(loan: LoanEntity)

    // Constante partagée définissant la durée d'emprunt par défaut (14 jours)
    companion object {
        const val DEFAULT_LOAN_DAYS = 14
    }
}

/**
 * Implémentation locale (Room) de LoanRepository : délègue les lectures et écritures
 * à LoanDao et calcule les dates d'emprunt / d'échéance.
 */
class OfflineLoanRepository(private val dao: LoanDao) : LoanRepository {

    // Récupère la liste des emprunts avec le nom de l'emprunteur depuis Room
    override fun getAll(): Flow<List<LoanWithBorrower>> = dao.getAllWithBorrower()

    // Observe en temps réel le nombre d'emprunts actifs (non rendus) pour un livre
    override fun activeCount(bookId: String): Flow<Int> = dao.countActive(bookId)

    // Crée et insère un LoanEntity avec la date actuelle et une date d'échéance calculée
    override suspend fun borrow(profileId: Int, book: Book, days: Int) {
        // Horodatage courant en millisecondes
        val now = System.currentTimeMillis()
        dao.insert(
            LoanEntity(
                profileId = profileId,
                bookId = book.id,
                title = book.title,
                authors = book.authors,
                thumbnailUrl = book.thumbnailUrl,
                loanDate = now,
                // Ajoute "days" jours convertis en millisecondes (24h * 60m * 60s * 1000ms = 86_400_000L)
                dueDate = now + days * 86_400_000L
            )
        )
    }

    // Met à jour l'emprunt dans Room en copiant l'objet avec returned = true
    override suspend fun giveBack(loan: LoanEntity) = dao.update(loan.copy(returned = true))

    // Supprime l'emprunt de la table "loans" via le DAO
    override suspend fun delete(loan: LoanEntity) = dao.delete(loan)
}