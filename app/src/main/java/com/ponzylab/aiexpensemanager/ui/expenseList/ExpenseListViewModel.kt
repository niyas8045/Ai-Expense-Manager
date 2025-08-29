package com.ponzylab.aiexpensemanager.ui.expenseList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponzylab.aiexpensemanager.data.Expense
import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseListViewModel @Inject constructor(private val expenseRepo: ExpenseRepo) : ViewModel() {

    // UI State
    data class UiState(
        val expenses: List<Expense> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()


    init {
        getAllExpenses()
    }

    private fun getAllExpenses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val expenses = expenseRepo.getAllExpenses()
            _uiState.update { it.copy(isLoading = false, expenses = expenses) }
        }
    }
}