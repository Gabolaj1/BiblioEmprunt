package com.example.bibliotheque.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bibliotheque.BibliothequeApp
import com.example.bibliotheque.ui.catalog.AddBookViewModel
import com.example.bibliotheque.ui.catalog.CatalogViewModel
import com.example.bibliotheque.ui.detail.BookDetailViewModel
import com.example.bibliotheque.ui.loans.LoansViewModel
import com.example.bibliotheque.ui.profiles.ProfileFormViewModel
import com.example.bibliotheque.ui.profiles.ProfilesViewModel

/** Fabrique unique de tous les ViewModels de l'application. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            CatalogViewModel(biblioApplication().container.booksRepository)
        }
        initializer {
            AddBookViewModel(biblioApplication().container.booksRepository)
        }
        initializer {
            val c = biblioApplication().container
            BookDetailViewModel(
                createSavedStateHandle(),
                c.booksRepository,
                c.loanRepository,
                c.profileRepository
            )
        }
        initializer {
            LoansViewModel(biblioApplication().container.loanRepository)
        }
        initializer {
            ProfilesViewModel(biblioApplication().container.profileRepository)
        }
        initializer {
            ProfileFormViewModel(
                createSavedStateHandle(),
                biblioApplication().container.profileRepository
            )
        }
    }
}

fun CreationExtras.biblioApplication(): BibliothequeApp =
    this[AndroidViewModelFactory.APPLICATION_KEY] as BibliothequeApp
