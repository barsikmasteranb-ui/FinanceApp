package com.example.financeapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

internal class TransactionViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    var uiState by mutableStateOf(MainUiState())
        private set

    init {
        repository.load { transactions ->
            uiState = if (transactions == null) {
                uiState.copy(
                    isLoading = false,
                    error = TransactionError.DATABASE_ERROR,
                )
            } else {
                transactions.fold(
                    MainUiState(isLoading = false, isDatabaseReady = true),
                ) { state, transaction ->
                    reduce(state, MainUiEvent.AddTransaction(transaction))
                }
            }
        }
    }

    fun onEvent(event: MainUiEvent) {
        if (!uiState.isDatabaseReady || uiState.isSaving) return

        if (event is MainUiEvent.AddTransaction) {
            val nextState = reduce(uiState, event)
            if (nextState.error != null) {
                uiState = nextState
                return
            }
            uiState = uiState.copy(isSaving = true)
            repository.save(event.transaction) { saved ->
                uiState = if (saved) {
                    nextState
                } else {
                    uiState.copy(
                        isSaving = false,
                        error = TransactionError.DATABASE_ERROR,
                    )
                }
            }
        } else {
            uiState = reduce(uiState, event)
        }
    }

    fun addTransaction() {
        val description = uiState.description.trim()
        val amount = uiState.amount.toIntOrNull()

        if (uiState.amount.isEmpty() || description.isEmpty()) {
            onEvent(MainUiEvent.InvalidTransaction)
        } else if (amount == null) {
            onEvent(MainUiEvent.AmountTooLarge)
        } else if (amount <= 0) {
            onEvent(MainUiEvent.InvalidTransaction)
        } else {
            onEvent(
                MainUiEvent.AddTransaction(
                    Transaction(
                        amount = amount,
                        type = uiState.type,
                        description = description,
                    ),
                ),
            )
        }
    }

    private fun reduce(state: MainUiState, event: MainUiEvent): MainUiState = when (event) {
        is MainUiEvent.AmountChanged -> {
            if (event.value.all(Char::isDigit)) {
                state.copy(amount = event.value, error = null)
            } else {
                state
            }
        }

        is MainUiEvent.DescriptionChanged -> {
            state.copy(description = event.value, error = null)
        }

        is MainUiEvent.TypeChanged -> {
            state.copy(type = event.type, error = null)
        }

        is MainUiEvent.AddTransaction -> {
            val transaction = event.transaction
            val nextBalance = state.balance + if (transaction.type == TransactionType.INCOME) {
                transaction.amount
            } else {
                -transaction.amount
            }

            state.copy(
                amount = "",
                description = "",
                balance = nextBalance,
                transactionCount = state.transactionCount + 1,
                transactions = state.transactions + transaction,
                error = null,
                isSaving = false,
            )
        }

        MainUiEvent.InvalidTransaction -> {
            state.copy(error = TransactionError.INVALID_INPUT)
        }

        MainUiEvent.AmountTooLarge -> {
            state.copy(error = TransactionError.AMOUNT_TOO_LARGE)
        }
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
