package com.example.bibliotheque.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.components.NoWindowInsets

/**
 * Racine de l'application, adaptée à la taille de l'écran :
 *  - téléphone (Compact)        → barre de navigation en bas
 *  - tablette / pliable (Medium, Expanded) → rail de navigation à gauche
 */
@Composable
fun BiblioApp(
    windowWidth: WindowWidthSizeClass,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    val destinations = if (UserSession.isVisitor) {
        listOf(topLevelDestinations.first()) // Uniquement le catalogue pour le visiteur
    } else {
        topLevelDestinations
    }

    val onTopLevelScreen = destinations.any { it.route == currentRoute }
    val compact = windowWidth == WindowWidthSizeClass.Compact
    val showBottomBar = compact && onTopLevelScreen
    val showRail = !compact && onTopLevelScreen

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(Modifier.fillMaxSize()) {
        if (showRail) {
            NavigationRail {
                destinations.forEach { destination ->
                    NavigationRailItem(
                        selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true,
                        onClick = { navigateTo(destination.route) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(stringResource(destination.label)) }
                    )
                }
            }
        }
        Scaffold(
            modifier = Modifier.weight(1f),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        destinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true,
                                onClick = { navigateTo(destination.route) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(stringResource(destination.label)) }
                            )
                        }
                    }
                }
            },
            contentWindowInsets = NoWindowInsets
        ) { padding ->
            // Quand la barre du bas est absente, on protège le contenu de la barre système.
            val contentModifier = if (showBottomBar) {
                Modifier.padding(padding)
            } else {
                Modifier
                    .padding(padding)
                    .navigationBarsPadding()
            }
            BiblioNavHost(
                navController = navController,
                compact = compact,
                modifier = contentModifier
            )
        }
    }
}
