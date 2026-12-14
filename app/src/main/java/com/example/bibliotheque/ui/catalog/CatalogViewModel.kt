package com.example.bibliotheque.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.BooksRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BookSortOrder { TITLE, YEAR, PAGES }

sealed interface CatalogState {
    data object Loading : CatalogState
    data class Success(val books: List<Book>) : CatalogState
    data object Error : CatalogState
}

class CatalogViewModel(private val repository: BooksRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _sortOrder = MutableStateFlow(BookSortOrder.TITLE)
    val sortOrder: StateFlow<BookSortOrder> = _sortOrder.asStateFlow()

    private val _state = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        search()
    }

    fun onQueryChange(value: String) {
        _query.value = value
        // Recherche instantanée (live search) lors de la frappe
        search()
    }

    fun onSortChange(order: BookSortOrder) {
        _sortOrder.value = order
        applySort()
    }

    private fun applySort() {
        val currentState = _state.value
        if (currentState is CatalogState.Success) {
            _state.value = CatalogState.Success(sortBooks(currentState.books, _sortOrder.value))
        }
    }

    private fun sortBooks(books: List<Book>, order: BookSortOrder): List<Book> {
        return when (order) {
            BookSortOrder.TITLE -> books.sortedBy { it.title.lowercase() }
            BookSortOrder.YEAR -> books.sortedByDescending { it.publishedDate ?: "0" }
            BookSortOrder.PAGES -> books.sortedByDescending { it.pageCount ?: 0 }
        }
    }

    /** Lance la recherche. Une requête vide affiche tout le catalogue (Room + exemples). */
    fun search() {
        val q = _query.value.trim()
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _state.value = try {
                val rawBooks = repository.search(q)
                CatalogState.Success(sortBooks(rawBooks, _sortOrder.value))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CatalogState.Error
            }
        }
    }

    companion object {
        const val DEFAULT_QUERY = "roman"
    }
}
