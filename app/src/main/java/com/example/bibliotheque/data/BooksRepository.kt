// Package de la couche "data" (accès aux données : base locale Room + API distante)
package com.example.bibliotheque.data

// Imports du DAO Room et des fonctions de conversion (Entity <-> modèle Book de l'UI)
import com.example.bibliotheque.data.local.BookDao
import com.example.bibliotheque.data.local.toBook
import com.example.bibliotheque.data.local.toEntity
// Imports du service réseau Retrofit et du DTO (objet brut reçu depuis l'API)
import com.example.bibliotheque.data.remote.BooksApi
import com.example.bibliotheque.data.remote.VolumeDto

/**
 * Contrat (interface) du Repository : définit les opérations disponibles pour le ViewModel,
 * sans exposer si les données viennent de Room, de l'API ou d'une liste locale.
 * Les fonctions sont "suspend" car elles font des opérations asynchrones (réseau / base de données).
 */
/**
 * Contrat (interface) du Repository : définit les opérations disponibles pour le ViewModel,
 * sans exposer si les données viennent de Room, de l'API ou d'une liste locale.
 * Les fonctions sont "suspend" car elles font des opérations asynchrones (réseau / base de données).
 */
interface BooksRepository {
    suspend fun search(query: String): List<Book>
    suspend fun getBook(id: String): Book
    suspend fun addCustomBook(book: Book)
    suspend fun deleteCustomBook(bookId: String)
}

/**
 * Implémentation concrète de BooksRepository qui combine :
 * - Room (bookDao) pour les livres ajoutés/sauvegardés localement
 * - Une liste d'exemples (getSampleBooks) comme secours/données de démonstration
 * - L'API distante (api : BooksApi) pour rechercher/récupérer des livres en ligne
 */
/**
 * Implémentation concrète de BooksRepository qui combine :
 * - Room (bookDao) pour les livres ajoutés/sauvegardés localement
 * - Une liste d'exemples (getSampleBooks) comme secours/données de démonstration
 * - L'API distante (api : BooksApi) pour rechercher/récupérer des livres en ligne
 */
class NetworkBooksRepository(
    private val api: BooksApi,
    private val bookDao: BookDao
) : BooksRepository {

    // Recherche des livres en combinant local (Room), exemples et API distante
    override suspend fun search(query: String): List<Book> {
        val localBooks = try {
            bookDao.getAll().map { it.toBook() }
            //si il y a un probleme avec la base de données on retourne une liste vide
        } catch (_: Exception) {
            emptyList()
        }

        val sampleBooks = getSampleBooks()
        val q = query.lowercase().trim()

        // Requête vide : tout le catalogue local (Room + exemples)
        if (q.isBlank()) {
            return (localBooks + sampleBooks).distinctBy { it.id }
        }

        // Filtre par mot-clé seulement sur les livres locaux et les exemples
        val localMatches = (localBooks + sampleBooks).distinctBy { it.id }.filter {
            it.title.lowercase().contains(q) ||
                    it.authors.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
        }

        // Les résultats de l'API sont déjà filtrés par Google : on ne les refiltre pas
        val remoteBooks = try {
            api.search(q).items.map { it.toBook() }.distinctBy { it.id }
        } catch (_: Exception) {
            emptyList()
        }

        return (localMatches + remoteBooks).distinctBy { it.id }
    }

    // Récupère un livre précis par son id : d'abord en local (Room), puis via l'API, puis dans les exemples
    override suspend fun getBook(id: String): Book {
        val local = try {
            bookDao.getById(id)?.toBook()
        } catch (_: Exception) {
            null
        }
        if (local != null) return local

        return try {
            api.getVolume(id).toBook()
        } catch (_: Exception) {
            // Repli de sécurité si l'API échoue (hors ligne par exemple)
            getSampleBooks().firstOrNull { it.id == id } ?: getSampleBooks().first()
        }
    }

    // Ajoute un livre personnalisé dans la base locale Room (converti en BookEntity via toEntity())
    override suspend fun addCustomBook(book: Book) {
        bookDao.insert(book.toEntity())
    }

    // Supprime un livre personnalisé de la base locale Room à partir de son id
    override suspend fun deleteCustomBook(bookId: String) {
        bookDao.delete(bookId)
    }
}

/**
 * Fournit une liste statique de livres d'exemple pour garantir du contenu
 * même sans connexion réseau ou avant d'avoir ajouté des livres dans Room.
 */
/**
 * Fournit une liste statique de livres d'exemple pour garantir du contenu
 * même sans connexion réseau ou avant d'avoir ajouté des livres dans Room.
 */
private fun getSampleBooks(): List<Book> = listOf(
    Book(
        id = "sample_1",
        title = "Les Misérables",
        authors = "Victor Hugo",
        description = "Un chef-d'œuvre de la littérature française qui suit le destin de Jean Valjean.",
        thumbnailUrl = null,
        publishedDate = "1862",
        pageCount = 1488
    ),
    Book(
        id = "sample_2",
        title = "Le Petit Prince",
        authors = "Antoine de Saint-Exupéry",
        description = "Un conte poétique et philosophique sous l'apparence d'un conte pour enfants.",
        thumbnailUrl = null,
        publishedDate = "1943",
        pageCount = 96
    ),
    Book(
        id = "sample_3",
        title = "Dune",
        authors = "Frank Herbert",
        description = "Roman de science-fiction monumental racontant l'épopée de Paul Atréides sur Arrakis.",
        thumbnailUrl = null,
        publishedDate = "1965",
        pageCount = 412
    ),
    Book(
        id = "sample_4",
        title = "1984",
        authors = "George Orwell",
        description = "Roman d'anticipation et dystopie décrivant une société sous surveillance totale.",
        thumbnailUrl = null,
        publishedDate = "1949",
        pageCount = 328
    ),
    Book(
        id = "sample_5",
        title = "L'Étranger",
        authors = "Albert Camus",
        description = "Roman philosophique explorant l'absurde à travers le personnage de Meursault.",
        thumbnailUrl = null,
        publishedDate = "1942",
        pageCount = 159
    ),
    Book(
        id = "sample_6",
        title = "Le Comte de Monte-Cristo",
        authors = "Alexandre Dumas",
        description = "Une fabuleuse histoire de vengeance et de rédemption menée par Edmond Dantès.",
        thumbnailUrl = null,
        publishedDate = "1844",
        pageCount = 1276
    ),
    Book(
        id = "sample_7",
        title = "Harry Potter à l'école des sorciers",
        authors = "J.K. Rowling",
        description = "Les débuts du jeune sorcier Harry Potter à Poudlard.",
        thumbnailUrl = null,
        publishedDate = "1997",
        pageCount = 308
    ),
)

/**
 * Fonction d'extension (mapper) qui transforme un VolumeDto (format JSON de l'API)
 * en objet Book propre, lisible et sécurisé pour l'affichage dans l'interface.
 */
/**
 * Fonction d'extension (mapper) qui transforme un VolumeDto (format JSON de l'API)
 * en objet Book propre, lisible et sécurisé pour l'affichage dans l'interface.
 */
fun VolumeDto.toBook(): Book = Book(
    id = id,
    title = volumeInfo.title,
    authors = volumeInfo.authors.joinToString(", ").ifBlank { "Auteur inconnu" },
    description = volumeInfo.description?.stripHtml()?.ifBlank { null }
        ?: "Aucune description disponible.",
    // L'API renvoie souvent des liens http : on force https pour éviter les blocages de chargement d'image.
    // L'API renvoie souvent des liens http : on force https pour éviter les blocages de chargement d'image.
    thumbnailUrl = volumeInfo.imageLinks?.thumbnail?.replace("http://", "https://"),
    publishedDate = volumeInfo.publishedDate,
    pageCount = volumeInfo.pageCount
)

/**
 * Nettoie une chaîne HTML venant de l'API (balises <br>, balises HTML et entités comme &amp; ou &quot;)
 * afin d'afficher un texte brut propre dans Compose.
 */

private fun String.stripHtml(): String =
    replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
        .replace(Regex("<[^>]*>"), " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .trim()