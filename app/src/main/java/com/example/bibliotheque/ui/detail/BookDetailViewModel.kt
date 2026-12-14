package com.example.bibliotheque.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.BooksRepository
import com.example.bibliotheque.data.LoanRepository
import com.example.bibliotheque.data.ProfileRepository
import com.example.bibliotheque.data.Role
import com.example.bibliotheque.data.local.ProfileEntity
import com.example.bibliotheque.data.local.roleOrDefault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BookState {
    data object Loading : BookState
    data class Success(val book: Book) : BookState
    data object Error : BookState
}

/** Résultat ponctuel d'une tentative d'emprunt (affiché dans un Snackbar). */
enum class BorrowEvent { SUCCESS, ALREADY_BORROWED, ERROR }

class BookDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val booksRepository: BooksRepository,
    private val loanRepository: LoanRepository,
    profileRepository: ProfileRepository
) : ViewModel() {

    /** Argument "bookId" de la route de navigation. */
    private val bookId: String = checkNotNull(savedStateHandle.get<String>("bookId"))

    private val _bookState = MutableStateFlow<BookState>(BookState.Loading)
    val bookState: StateFlow<BookState> = _bookState.asStateFlow()

    val profiles: StateFlow<List<ProfileEntity>> = profileRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val isBorrowed: StateFlow<Boolean> = loanRepository.activeCount(bookId)
        .map { it > 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _borrowEvent = MutableStateFlow<BorrowEvent?>(null)
    val borrowEvent: StateFlow<BorrowEvent?> = _borrowEvent.asStateFlow()

    init {
        loadBook()
    }

    fun loadBook() {
        _bookState.value = BookState.Loading
        viewModelScope.launch {
            _bookState.value = try {
                BookState.Success(booksRepository.getBook(bookId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BookState.Error
            }
        }
    }

    fun borrow(profileId: Int) {
        val book = (_bookState.value as? BookState.Success)?.book ?: return
        viewModelScope.launch {
            // Règle métier : un seul exemplaire, donc pas de double emprunt.
            if (loanRepository.activeCount(bookId).first() > 0) {
                _borrowEvent.value = BorrowEvent.ALREADY_BORROWED
                return@launch
            }
            _borrowEvent.value = try {
                loanRepository.borrow(profileId, book)
                BorrowEvent.SUCCESS
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BorrowEvent.ERROR
            }
        }
    }

    fun consumeEvent() {
        _borrowEvent.value = null
    }

    fun deleteBook(profileId: Int, onDeleted: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val profile = profiles.first().firstOrNull { it.id == profileId }
            if (profile == null) {
                onError("Profil introuvable")
                return@launch
            }
            val role = profile.roleOrDefault()
            if (role != Role.ADMIN && role != Role.BIBLIOTHECAIRE) {
                onError("Seul un Administrateur ou un Bibliothécaire peut supprimer un livre.")
                return@launch
            }
            try {
                booksRepository.deleteCustomBook(bookId)
                onDeleted()
            } catch (e: Exception) {
                onError("Erreur lors de la suppression : ${e.localizedMessage}")
            }
        }
    }
}
