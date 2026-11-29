package com.example.financeapp.legacy

import com.example.financeapp.R
import com.example.financeapp.FinanceAppTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Выносим суммы в константы
private const val INCOME_AMOUNT = 500
private const val EXPENSE_AMOUNT = 250

@Composable
@Suppress("FunctionNaming")
internal fun FinanceAppScreen() {
    // Храним наше состояние
    var state by remember { mutableStateOf(MainUiState()) }

    // Функция для обработки событий (вызывает reducer)
    fun onEvent(event: MainUiEvent) {
        state = reduce(state, event)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(
                    R.string.balance_summary,
                    state.balance,
                    state.transactionCount,
                ),
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                val transaction = Transaction(TransactionType.INCOME, INCOME_AMOUNT)
                onEvent(MainUiEvent.AddTransaction(transaction))
            }) {
                Text(text = stringResource(R.string.add_income_button))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                val transaction = Transaction(TransactionType.EXPENSE, EXPENSE_AMOUNT)
                onEvent(MainUiEvent.AddTransaction(transaction))
            }) {
                Text(text = stringResource(R.string.add_expense_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("FunctionNaming", "UnusedPrivateFunction")
private fun FinanceAppScreenPreview() {
    FinanceAppTheme {
        FinanceAppScreen()
    }
}
