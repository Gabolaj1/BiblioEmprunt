package com.example.bibliotheque.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotheque.data.ProfileRepository
import com.example.bibliotheque.data.local.ProfileEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Liste des profils (Read) et suppression (Delete). */
class ProfilesViewModel(private val repository: ProfileRepository) : ViewModel() {

    val profiles: StateFlow<List<ProfileEntity>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(profile: ProfileEntity) {
        viewModelScope.launch { repository.delete(profile) }
    }
}
