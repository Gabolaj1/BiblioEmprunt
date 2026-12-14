// Package principal de l'application
package com.example.bibliotheque

// Imports Android et Jetpack Compose pour le cycle de vie, l'affichage plein écran et l'état UI
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
// Imports des écrans de connexion/session, de la navigation principale, du formulaire profil et du thème
import com.example.bibliotheque.ui.auth.LoginScreen
import com.example.bibliotheque.ui.auth.UserSession
import com.example.bibliotheque.ui.navigation.BiblioApp
import com.example.bibliotheque.ui.profiles.ProfileFormRoute
import com.example.bibliotheque.ui.theme.BibliothequeTheme

// Active l'utilisation d'API Material 3 encore marquées expérimentales (TopAppBar, WindowSizeClass)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
class MainActivity : ComponentActivity() {

    // Méthode appelée par Android lors de la création de l'activité
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permet au contenu Compose de s'étendre bord à bord (sous les barres système status/navigation)
        enableEdgeToEdge()

        // Définit la racine de l'interface utilisateur en Jetpack Compose
        setContent {
            // Applique le thème personnalisé de l'application (couleurs claires/sombres, typographie)
            BibliothequeTheme {
                // Calcule la catégorie de largeur d'écran (Compact, Medium, Expanded) pour adapter l'UI téléphone/tablette
                val windowSize = calculateWindowSizeClass(this)

                // Récupère l'instance globale de BibliothequeApp pour accéder à son AppContainer (repositories)
                val app = application as BibliothequeApp

                // Observe la liste des profils depuis Room sous forme d'état Compose (mis à jour en direct)
                val profiles by app.container.profileRepository.getAll().collectAsState(initial = emptyList())

                // Conteneur de fond utilisant la couleur "background" du thème
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Vérifie si aucun utilisateur n'est connecté dans la session courante
                    if (UserSession.isLoggedOut) {
                        // État local pour basculer entre l'écran de connexion et le formulaire de création de profil
                        var showCreateProfile by remember { mutableStateOf(false) }

                        if (showCreateProfile) {
                            // Affiche le formulaire de création d'un profil puis revient à l'écran de connexion une fois terminé
                            ProfileFormRoute(
                                onDone = { showCreateProfile = false }
                            )
                        } else {
                            // Affiche l'écran de connexion (profil existant, visiteur, administrateur ou création de profil)
                            LoginScreen(
                                profiles = profiles,
                                onLoginVisitor = { UserSession.loginAsVisitor() },
                                onLoginAdmin = { username -> UserSession.loginAsAdmin(username) },
                                onLoginProfile = { profile -> UserSession.loginAsProfile(profile) },
                                onCreateProfileClick = { showCreateProfile = true }
                            )
                        }
                    } else {
                        // Une fois connecté, lance l'application principale avec la navigation et la taille d'écran courante
                        BiblioApp(windowWidth = windowSize.widthSizeClass)
                    }
                }
            }
        }
    }
}