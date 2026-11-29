package com.example.financeapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

internal class TransactionViewModel : ViewModel() {
    var uiState by mutableStateOf(MainUiState())
        private set

    // Шаг 13: Вход для событий
    fun onEvent(event: MainUiEvent) {
        uiState = reduce(uiState, event)
    }

    fun addTransaction() {
        val description = uiState.description.trim()

        // Шаг 22: Проверка на пустые поля
        if (uiState.amount.isEmpty() || description.isEmpty()) {
            onEvent(MainUiEvent.InvalidTransaction)
            return
        }

        // Шаг 23: Проверка на слишком большую сумму и ноль
        val amount = uiState.amount.toIntOrNull()
        if (amount == null) {
            onEvent(MainUiEvent.AmountTooLarge)
            return
        }
        if (amount <= 0) {
            onEvent(MainUiEvent.InvalidTransaction)
            return
        }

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

        // Шаги 19-21: Добавление успешной транзакции в состояние
        is MainUiEvent.AddTransaction -> {
            val transaction = event.transaction
            val nextBalance = state.balance + if (transaction.type == TransactionType.INCOME) {
                transaction.amount
            } else {
                -transaction.amount
            }

            // Шаг 21: Запись успешной операции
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
