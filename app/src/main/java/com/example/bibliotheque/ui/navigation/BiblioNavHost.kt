package com.example.bibliotheque.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.catalog.AddBookRoute
import com.example.bibliotheque.ui.catalog.CatalogRoute
import com.example.bibliotheque.ui.detail.BookDetailRoute
import com.example.bibliotheque.ui.loans.LoansRoute
import com.example.bibliotheque.ui.profiles.ProfileFormRoute
import com.example.bibliotheque.ui.profiles.ProfilesRoute

@Composable
fun BiblioNavHost(
    navController: NavHostController,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.CATALOG,
        modifier = modifier
    ) {
        composable(Routes.CATALOG) {
            CatalogRoute(
                onBookClick = { id -> navController.navigate(Routes.bookDetail(id)) },
                onAddBook = { navController.navigate(Routes.addBook()) }
            )
        }
        composable(Routes.ADD_BOOK) {
            AddBookRoute(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.BOOK_DETAIL,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) {
            BookDetailRoute(
                compact = compact,
                onBack = { navController.popBackStack() },
                onCreateProfile = { navController.navigate(Routes.profileForm()) }
            )
        }
        composable(Routes.LOANS) {
            LoansRoute()
        }
        composable(Routes.PROFILES) {
            val sessionProfile = UserSession.currentProfile
            val canViewAll = UserSession.canDelete
            if (!canViewAll && sessionProfile != null) {
                LaunchedEffect(sessionProfile.id) {
                    navController.navigate(Routes.profileForm(sessionProfile.id)) {
                        popUpTo(Routes.CATALOG)
                    }
                }
            } else if (!canViewAll && sessionProfile == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Mode Visiteur : veuillez créer un compte pour accéder à votre profil.")
                }
            } else {
                ProfilesRoute(
                    onAdd = { navController.navigate(Routes.profileForm()) },
                    onEdit = { id -> navController.navigate(Routes.profileForm(id)) }
                )
            }
        }
        composable(
            route = Routes.PROFILE_FORM,
            arguments = listOf(navArgument("profileId") { type = NavType.IntType })
        ) {
            ProfileFormRoute(onDone = { navController.popBackStack() })
        }
    }
}
