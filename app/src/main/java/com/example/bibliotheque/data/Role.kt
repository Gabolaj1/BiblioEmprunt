package com.example.bibliotheque.data

import androidx.annotation.StringRes
import com.example.bibliotheque.R

/** Rôles possibles d'un profil. Le nom de l'enum est stocké dans Room. */
enum class Role(@StringRes val labelRes: Int) {
    LECTEUR(R.string.role_reader),
    BIBLIOTHECAIRE(R.string.role_librarian),
    ADMIN(R.string.role_admin);

    companion object {
        fun fromName(name: String?): Role = entries.firstOrNull { it.name == name } ?: LECTEUR
    }
}
