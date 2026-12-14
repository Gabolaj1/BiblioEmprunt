package com.example.bibliotheque.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.bibliotheque.R

/** Toutes les routes du NavController (5 écrans). */
object Routes {
    const val CATALOG = "catalog"
    const val LOANS = "loans"
    const val PROFILES = "profiles"
    const val BOOK_DETAIL = "book/{bookId}"
    const val PROFILE_FORM = "profile_form/{profileId}"
    const val ADD_BOOK = "add_book"

    fun bookDetail(bookId: String) = "book/$bookId"

    /** profileId = 0 pour créer un nouveau profil. */
    fun profileForm(profileId: Int = 0) = "profile_form/$profileId"
    fun addBook() = ADD_BOOK
}

/** Écran accessible depuis la barre (ou le rail) de navigation. */
data class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
)

val topLevelDestinations = listOf(
    TopLevelDestination(Routes.CATALOG, R.string.nav_catalog, Icons.AutoMirrored.Filled.LibraryBooks),
    TopLevelDestination(Routes.LOANS, R.string.nav_loans, Icons.Filled.Bookmarks),
    TopLevelDestination(Routes.PROFILES, R.string.nav_profiles, Icons.Filled.People)
)
