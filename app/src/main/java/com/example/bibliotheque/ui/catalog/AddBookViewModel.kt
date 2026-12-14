package com.example.bibliotheque.ui.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotheque.data.Book
import com.example.bibliotheque.data.BooksRepository
import kotlinx.coroutines.launch
import java.util.UUID

class AddBookViewModel(
    private val booksRepository: BooksRepository
) : ViewModel() {

    var title by mutableStateOf("")
        private set

    var authors by mutableStateOf("")
        private set

    var description by mutableStateOf("")
        private set

    var pageCountStr by mutableStateOf("")
        private set

    var publishedDate by mutableStateOf("")
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onTitleChange(v: String) { title = v }
    fun onAuthorsChange(v: String) { authors = v }
    fun onDescriptionChange(v: String) { description = v }
    fun onPageCountChange(v: String) { pageCountStr = v }
    fun onPublishedDateChange(v: String) { publishedDate = v }

    fun saveBook(onSuccess: () -> Unit) {
        if (title.isBlank() || authors.isBlank()) {
            errorMessage = "Le titre et l'auteur sont obligatoires"
            return
        }
        viewModelScope.launch {
            val book = Book(
                id = "custom_" + UUID.randomUUID().toString(),
                title = title.trim(),
                authors = authors.trim(),
                description = description.trim().ifEmpty { "Aucune description." },
                thumbnailUrl = null,
                publishedDate = publishedDate.trim().ifEmpty { null },
                pageCount = pageCountStr.toIntOrNull()
            )
            booksRepository.addCustomBook(book)
            onSuccess()
        }
    }
}
