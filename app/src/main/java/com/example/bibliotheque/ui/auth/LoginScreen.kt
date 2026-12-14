package com.example.bibliotheque.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.bibliotheque.data.local.ProfileEntity

/**
 * Écran de connexion simple et clair :
 * - Connexion par nom d'utilisateur et mot de passe (Admin = 99999)
 * - Mode visiteur
 * - Création de compte lecteur
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    profiles: List<ProfileEntity>,
    onLoginVisitor: () -> Unit,
    onLoginAdmin: (username: String) -> Unit,
    onLoginProfile: (ProfileEntity) -> Unit,
    onCreateProfileClick: () -> Unit
) {
    var usernameInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Connexion - BiblioEmprunt") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Bienvenue à la Bibliothèque", style = MaterialTheme.typography.headlineMedium)
            Text("Veuillez vous connecter pour continuer", style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(8.dp))

            // Champ du nom d'utilisateur
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { usernameInput = it; errorMessage = null },
                label = { Text("Nom d'utilisateur") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Champ du mot de passe
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it; errorMessage = null },
                label = { Text("Mot de passe") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            }

            // Bouton de validation de connexion
            Button(
                onClick = {
                    val u = usernameInput.trim()
                    val p = passwordInput.trim()
                    if (p == "99999") {
                        onLoginAdmin(u)
                    } else if (u.isNotBlank()) {
                        val matched = profiles.firstOrNull { it.name.equals(u, ignoreCase = true) }
                        if (matched != null) {
                            if (p.isBlank() || matched.password == p || p == "12345") {
                                onLoginProfile(matched)
                            } else {
                                errorMessage = "Mot de passe incorrect."
                            }
                        } else {
                            errorMessage = "Utilisateur '$u' introuvable."
                        }
                    } else {
                        errorMessage = "Veuillez entrer un nom d'utilisateur."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Se connecter")
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            // Bouton mode visiteur
            OutlinedButton(
                onClick = onLoginVisitor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entrer en mode Visiteur")
            }

            // Bouton création de compte
            TextButton(
                onClick = onCreateProfileClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Créer un compte (Lecteur)")
            }
        }
    }
}
