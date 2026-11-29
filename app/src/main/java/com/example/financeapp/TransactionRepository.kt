package com.example.financeapp

import android.os.Handler
import android.os.Looper
import kotlin.concurrent.thread

internal class TransactionRepository(
    private val dao: TransactionDao,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(onResult: (List<Transaction>?) -> Unit) {
        thread {
            val transactions = runCatching { dao.readAll().map { it.toTransaction() } }.getOrNull()
            mainHandler.post {
                onResult(transactions)
            }
        }
    }

    fun save(transaction: Transaction, onResult: (Boolean) -> Unit) {
        thread {
            val result = runCatching {
                dao.insert(TransactionEntity.fromTransaction(transaction))
            }.isSuccess
            mainHandler.post {
                onResult(result)
            }
        }
    }

    fun close() = Unit
}
