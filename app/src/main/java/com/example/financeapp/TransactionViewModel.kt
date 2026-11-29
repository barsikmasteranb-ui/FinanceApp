package com.example.financeapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

internal class TransactionViewModel : ViewModel() {
    var uiState by mutableStateOf(MainUiState())
        private set

    fun onEvent(event: MainUiEvent) {
        uiState = reduce(uiState, event)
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
            )
        }

        MainUiEvent.InvalidTransaction -> {
            state.copy(error = TransactionError.INVALID_INPUT)
        }

        MainUiEvent.AmountTooLarge -> {
            state.copy(error = TransactionError.AMOUNT_TOO_LARGE)
        }
    }
}
