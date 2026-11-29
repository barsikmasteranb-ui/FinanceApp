package com.example.financeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
@Suppress("FunctionNaming")
internal fun TransactionScreen(viewModel: TransactionViewModel, showBalance: Boolean, onOpenSettings: () -> Unit) {
    val state = viewModel.uiState

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.transaction_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.settings_title))
            }
            if (showBalance) {
                Text(stringResource(R.string.balance_summary, state.balance, state.transactionCount))
            } else {
                Text(stringResource(R.string.transaction_count, state.transactionCount))
            }
            if (state.isLoading) {
                Text(stringResource(R.string.transaction_loading))
            }

            TransactionForm(viewModel = viewModel, state = state)

            if (state.error != null) {
                ErrorSection(error = state.error)
            }
            if (state.transactions.isNotEmpty()) {
                HistorySection(transactions = state.transactions)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionForm(viewModel: TransactionViewModel, state: MainUiState) {
    val isEnabled = state.isDatabaseReady && !state.isSaving

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = state.description,
            onValueChange = { viewModel.onEvent(MainUiEvent.DescriptionChanged(it)) },
            label = { Text(stringResource(R.string.transaction_description)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled,
        )
        OutlinedTextField(
            value = state.amount,
            onValueChange = { viewModel.onEvent(MainUiEvent.AmountChanged(it)) },
            label = { Text(stringResource(R.string.transaction_amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.type == TransactionType.EXPENSE,
                onClick = { viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.EXPENSE)) },
                label = { Text(stringResource(R.string.transaction_expense)) },
                enabled = isEnabled,
            )
            FilterChip(
                selected = state.type == TransactionType.INCOME,
                onClick = { viewModel.onEvent(MainUiEvent.TypeChanged(TransactionType.INCOME)) },
                label = { Text(stringResource(R.string.transaction_income)) },
                enabled = isEnabled,
            )
        }
        Button(
            onClick = { viewModel.addTransaction() },
            modifier = Modifier.fillMaxWidth(),
            enabled = isEnabled,
        ) {
            Text(stringResource(R.string.transaction_add))
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ErrorSection(error: TransactionError) {
    Text(
        text = stringResource(
            when (error) {
                TransactionError.INVALID_INPUT -> R.string.transaction_invalid_input
                TransactionError.AMOUNT_TOO_LARGE -> R.string.transaction_amount_too_large
                TransactionError.DATABASE_ERROR -> R.string.transaction_database_error
            },
        ),
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
@Suppress("FunctionNaming")
private fun HistorySection(transactions: List<Transaction>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            stringResource(R.string.transaction_history),
            style = MaterialTheme.typography.titleMedium,
        )
        transactions.reversed().forEach { transaction ->
            val formatRes = if (transaction.type == TransactionType.INCOME) {
                R.string.transaction_history_income
            } else {
                R.string.transaction_history_expense
            }
            Text(stringResource(formatRes, transaction.description, transaction.amount))
        }
    }
}
