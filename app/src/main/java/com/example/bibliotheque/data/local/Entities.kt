// Package de la couche d'accès aux données locales (Room)
package com.example.bibliotheque.data.local

// Annotations Room pour définir les tables, clés étrangères, index et champs imbriqués
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
// Modèles du domaine / de l'interface utilisateur
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.Role

/**
 * Profil d'un utilisateur de la bibliothèque (CRUD : nom, photo, rôle).
 * Représente la table SQLite "profiles".
 */
@Entity(tableName = "profiles")
data class ProfileEntity(
    // Clé primaire auto-générée par SQLite (0 indique un nouvel enregistrement lors de l'insertion)
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    // Nom de l'utilisateur
    val name: String,
    // Mot de passe (valeur par défaut "12345")
    val password: String = "12345",
    // URI ou chemin de la photo de profil (peut être null si aucune photo n'est définie)
    val photoUri: String?,
    /** Nom de l'enum [Role] stocké sous forme de texte en base (par défaut "LECTEUR"). */
    val role: String = "LECTEUR"
)

// Fonction d'extension qui convertit la chaîne "role" en valeur de l'enum Role (avec valeur par défaut si invalide)
fun ProfileEntity.roleOrDefault(): Role = Role.fromName(role)

/**
 * Emprunt d'un livre par un profil. Supprimé automatiquement si le profil est supprimé.
 * Représente la table SQLite "loans".
 */
@Entity(
    tableName = "loans",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,          // Table parente référencée
            parentColumns = ["id"],               // Colonne clé primaire dans "profiles"
            childColumns = ["profileId"],         // Colonne clé étrangère dans "loans"
            onDelete = ForeignKey.CASCADE         // Supprime l'emprunt si le profil parent est supprimé
        )
    ],
    // Index sur profileId pour accélérer les jointures et recherches par emprunteur
    indices = [Index("profileId")]
)
data class LoanEntity(
    // Identifiant unique auto-généré de l'emprunt
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    // Identifiant du profil ayant emprunté le livre (lié à ProfileEntity.id)
    val profileId: Int,
    // Identifiant du livre emprunté
    val bookId: String,
    // Titre du livre conservé dans l'emprunt pour l'affichage rapide
    val title: String,
    // Auteur(s) du livre
    val authors: String,
    // URL de la miniature/couverture (optionnelle)
    val thumbnailUrl: String?,
    // Date d'emprunt (timestamp en millisecondes)
    val loanDate: Long,
    // Date de retour prévue / d'échéance (timestamp en millisecondes)
    val dueDate: Long,
    // Indique si le livre a déjà été retourné (false par défaut)
    val returned: Boolean = false
)

/**
 * Classe intermédiaire utilisée pour recevoir le résultat d'une requête JOIN
 * entre la table "loans" et le nom de l'emprunteur issu de "profiles".
 */
data class LoanWithBorrower(
    // Intègre toutes les colonnes de LoanEntity directement dans ce résultat
    @Embedded val loan: LoanEntity,
    // Nom de l'utilisateur récupéré via la jointure SQL
    val borrowerName: String
)

/**
 * Livre créé localement par l'utilisateur (stocké dans Room).
 * Représente la table SQLite "local_books".
 */
@Entity(tableName = "local_books")
data class BookEntity(
    // Identifiant unique du livre (clé primaire non auto-générée)
    @PrimaryKey val id: String,
    // Titre du livre
    val title: String,
    // Auteur(s)
    val authors: String,
    // Résumé ou description
    val description: String,
    // URL de couverture (optionnelle)
    val thumbnailUrl: String?,
    // Date de publication (optionnelle)
    val publishedDate: String?,
    // Nombre de pages (optionnel)
    val pageCount: Int?
)

// Convertit une entité Room BookEntity en modèle Book utilisé par l'application / l'UI
fun BookEntity.toBook(): Book = Book(
    id = id,
    title = title,
    authors = authors,
    description = description,
    thumbnailUrl = thumbnailUrl,
    publishedDate = publishedDate,
    pageCount = pageCount
)

// Convertit un modèle Book en entité Room BookEntity pour l'enregistrer en base locale
fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    authors = authors,
    description = description,
    thumbnailUrl = thumbnailUrl,
    publishedDate = publishedDate,
    pageCount = pageCount
)