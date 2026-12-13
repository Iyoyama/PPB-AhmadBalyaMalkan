package com.example.task14_moneytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType
import com.example.task14_moneytracker.repository.TransactionRepository
import com.example.task14_moneytracker.utils.calculateTotalExpense
import com.example.task14_moneytracker.utils.calculateTotalIncome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MoneyTrackerUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val transactions: List<MoneyTransaction> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val statusMessage: String? = null
)

class MoneyTrackerViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoneyTrackerUiState())
    val uiState: StateFlow<MoneyTrackerUiState> = _uiState.asStateFlow()

    init {
        refreshTransactions()
    }

    fun refreshTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                repository.getAllTransactions()
            }.onSuccess { list ->
                val income = calculateTotalIncome(list)
                val expense = calculateTotalExpense(list)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSaving = false,
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSaving = false,
                        statusMessage = "Gagal memuat transaksi: ${throwable.message}"
                    )
                }
            }
        }
    }

    fun saveTransaction(
        existingId: Long = 0L,
        title: String,
        type: TransactionType,
        category: String,
        amount: Double,
        date: String,
        note: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val transaction = MoneyTransaction(
                id = existingId,
                title = title.trim(),
                type = type,
                category = category,
                amount = amount,
                date = date,
                note = note.trim()
            )
            runCatching {
                repository.saveTransaction(transaction)
                repository.getAllTransactions()
            }.onSuccess { list ->
                val income = calculateTotalIncome(list)
                val expense = calculateTotalExpense(list)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSaving = false,
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense,
                        statusMessage = if (existingId <= 0L) {
                            "Transaksi berhasil ditambahkan"
                        } else {
                            "Transaksi berhasil diperbarui"
                        }
                    )
                }
                onSaved()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = "Gagal menyimpan transaksi: ${throwable.message}"
                    )
                }
            }
        }
    }

    fun deleteTransaction(transaction: MoneyTransaction) {
        viewModelScope.launch {
            runCatching {
                repository.deleteTransaction(transaction.id)
                repository.getAllTransactions()
            }.onSuccess { list ->
                val income = calculateTotalIncome(list)
                val expense = calculateTotalExpense(list)
                _uiState.update {
                    it.copy(
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense,
                        statusMessage = "Transaksi \"${transaction.title}\" dihapus"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(statusMessage = "Gagal menghapus transaksi: ${throwable.message}")
                }
            }
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            runCatching {
                repository.resetSeedData()
                repository.getAllTransactions()
            }.onSuccess { list ->
                val income = calculateTotalIncome(list)
                val expense = calculateTotalExpense(list)
                _uiState.update {
                    it.copy(
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense,
                        statusMessage = "Data simulasi berhasil dimuat ulang"
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(statusMessage = "Gagal memuat ulang data: ${throwable.message}")
                }
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MoneyTrackerViewModel(repository) as T
                }
            }
    }
}
