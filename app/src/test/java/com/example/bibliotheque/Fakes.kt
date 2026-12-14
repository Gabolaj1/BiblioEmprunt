package com.example.bibliotheque

import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.BooksRepository
import com.example.bibliotheque.data.LoanRepository
import com.example.bibliotheque.data.ProfileRepository
import com.example.bibliotheque.data.local.LoanEntity
import com.example.bibliotheque.data.local.LoanWithBorrower
import com.example.bibliotheque.data.local.ProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

/** Remplace Dispatchers.Main (inexistant dans les tests JVM) par un dispatcher de test. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

object FakeData {
    val books = listOf(
        Book("b1", "Dune", "Frank Herbert", "Une épopée sur Arrakis.", null, "1965", 412),
        Book("b2", "Fondation", "Isaac Asimov", "La chute de l'Empire galactique.", null, "1951", 255)
    )
}

class FakeBooksRepository(
    private val initialBooks: List<Book> = FakeData.books,
    var fail: Boolean = false
) : BooksRepository {
    var lastQuery: String? = null
    val customBooks = mutableListOf<Book>()

    override suspend fun search(query: String): List<Book> {
        lastQuery = query
        if (fail) throw IOException("Pas de réseau")
        return customBooks + initialBooks
    }

    override suspend fun getBook(id: String): Book {
        if (fail) throw IOException("Pas de réseau")
        return (customBooks + initialBooks).firstOrNull { it.id == id } ?: initialBooks.first()
    }

    override suspend fun addCustomBook(book: Book) {
        customBooks.add(book)
    }

    override suspend fun deleteCustomBook(bookId: String) {
        customBooks.removeIf { it.id == bookId }
    }
}

class FakeProfileRepository(initial: List<ProfileEntity> = emptyList()) : ProfileRepository {
    val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    override fun getAll(): Flow<List<ProfileEntity>> =
        items.map { list -> list.sortedBy { it.name.lowercase() } }

    override fun getById(id: Int): Flow<ProfileEntity?> =
        items.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun insert(profile: ProfileEntity) {
        items.update { it + profile.copy(id = nextId++) }
    }

    override suspend fun update(profile: ProfileEntity) {
        items.update { list -> list.map { if (it.id == profile.id) profile else it } }
    }

    override suspend fun delete(profile: ProfileEntity) {
        items.update { list -> list.filterNot { it.id == profile.id } }
    }
}

class FakeLoanRepository : LoanRepository {
    val loans = MutableStateFlow<List<LoanEntity>>(emptyList())
    private var nextId = 1

    override fun getAll(): Flow<List<LoanWithBorrower>> =
        loans.map { list -> list.map { LoanWithBorrower(it, "Testeur") } }

    override fun activeCount(bookId: String): Flow<Int> =
        loans.map { list -> list.count { it.bookId == bookId && !it.returned } }

    override suspend fun borrow(profileId: Int, book: Book, days: Int) {
        loans.update {
            it + LoanEntity(
                id = nextId++,
                profileId = profileId,
                bookId = book.id,
                title = book.title,
                authors = book.authors,
                thumbnailUrl = book.thumbnailUrl,
                loanDate = 0L,
                dueDate = days * 86_400_000L
            )
        }
    }

    override suspend fun giveBack(loan: LoanEntity) {
        loans.update { list -> list.map { if (it.id == loan.id) it.copy(returned = true) else it } }
    }

    override suspend fun delete(loan: LoanEntity) {
        loans.update { list -> list.filterNot { it.id == loan.id } }
    }
}
