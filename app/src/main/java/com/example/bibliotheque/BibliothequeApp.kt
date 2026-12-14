package com.example.bibliotheque

import android.app.Application
import com.example.bibliotheque.data.AppContainer

/** Classe Application : crée le conteneur de dépendances une seule fois. */
class BibliothequeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
