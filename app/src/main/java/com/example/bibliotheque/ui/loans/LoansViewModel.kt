package com.example.bibliotheque.ui.loans

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotheque.data.LoanRepository
import com.example.bibliotheque.data.local.LoanEntity
import com.example.bibliotheque.data.local.LoanWithBorrower
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LoansViewModel(private val repository: LoanRepository) : ViewModel() {

    val loans: StateFlow<List<LoanWithBorrower>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun giveBack(loan: LoanEntity) {
        viewModelScope.launch { repository.giveBack(loan) }
    }

    fun delete(loan: LoanEntity) {
        viewModelScope.launch { repository.delete(loan) }
    }
}
