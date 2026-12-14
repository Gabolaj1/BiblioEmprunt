package com.example.bibliotheque.ui.profiles

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Copie la photo choisie dans le stockage interne de l'application.
 * Ainsi l'URI reste valide même si l'image d'origine est déplacée ou supprimée.
 * Retourne l'URI (file://) de la copie, ou null en cas d'échec.
 */
suspend fun copyPhotoToInternalStorage(context: Context, source: Uri): String? =
    withContext(Dispatchers.IO) {
        try {
            val target = File(context.filesDir, "profile_${System.currentTimeMillis()}.jpg")
            val input = context.contentResolver.openInputStream(source) ?: return@withContext null
            input.use { stream -> target.outputStream().use { out -> stream.copyTo(out) } }
            Uri.fromFile(target).toString()
        } catch (e: IOException) {
            null
        }
    }
