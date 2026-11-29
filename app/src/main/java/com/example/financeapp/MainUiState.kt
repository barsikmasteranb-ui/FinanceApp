package com.example.financeapp

// Начальный баланс
internal const val INITIAL_BALANCE = 25_000

// Модель состояния экрана
internal data class MainUiState(
    val balance: Int = INITIAL_BALANCE,
    val transactionCount: Int = 0
)

// Типы транзакций
internal enum class TransactionType {
    INCOME,
    EXPENSE,
}

// Модель самой транзакции
internal data class Transaction(
    val type: TransactionType,
    val amount: Int,
)

// События, которые приходят от UI
internal sealed interface MainUiEvent {
    data class AddTransaction(val transaction: Transaction) : MainUiEvent
}

// Reducer — чистая функция обновления состояния
internal fun reduce(
    state: MainUiState,
    event: MainUiEvent,
): MainUiState = when (event) {
    is MainUiEvent.AddTransaction -> {
        val transaction = event.transaction
        // Проверка, что сумма положительная
        require(transaction.amount > 0) { "Amount must be positive" }

        // Доход прибавляем, расход отнимаем
        val change = when (transaction.type) {
            TransactionType.INCOME -> transaction.amount
            TransactionType.EXPENSE -> -transaction.amount
        }

        state.copy(
            balance = state.balance + change,
            transactionCount = state.transactionCount + 1,
        )
    }
}
