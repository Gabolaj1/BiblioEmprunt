package com.example.bibliotheque.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.bibliotheque.data.Role
import com.example.bibliotheque.data.local.ProfileEntity
import com.example.bibliotheque.data.local.roleOrDefault

/**
 * Gère la session active de l'utilisateur (visiteur, admin, ou profil lecteur).
 */
object UserSession {
    var isLoggedOut by mutableStateOf(true)
    var isVisitor by mutableStateOf(false)
    var isAdminSession by mutableStateOf(false)
    var adminUsername by mutableStateOf("Administrateur")
    var currentProfile by mutableStateOf<ProfileEntity?>(null)

    // Vérifie si l'utilisateur peut emprunter des livres
    val canBorrow: Boolean
        get() = !isVisitor && !isLoggedOut

    // Seul l'administrateur peut ajouter et supprimer des livres
    val canAddBook: Boolean
        get() = isAdminSession || currentProfile?.roleOrDefault() == Role.ADMIN

    val canDelete: Boolean
        get() = isAdminSession || currentProfile?.roleOrDefault() == Role.ADMIN

    fun loginAsVisitor() {
        isLoggedOut = false
        isVisitor = true
        isAdminSession = false
        currentProfile = null
    }

    fun loginAsAdmin(username: String) {
        isLoggedOut = false
        isVisitor = false
        isAdminSession = true
        adminUsername = username.ifBlank { "Administrateur" }
        currentProfile = null
    }

    fun loginAsProfile(profile: ProfileEntity) {
        isLoggedOut = false
        isVisitor = false
        isAdminSession = profile.roleOrDefault() == Role.ADMIN
        currentProfile = profile
    }

    fun logout() {
        isLoggedOut = true
        isVisitor = false
        isAdminSession = false
        currentProfile = null
    }
}
