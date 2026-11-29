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
            val transactions = try {
                dao.readAll().map { it.toTransaction() }
            } catch (t: Throwable) {
                t.printStackTrace()
                null
            }
            mainHandler.post {
                onResult(transactions)
            }
        }
    }

    fun save(transaction: Transaction, onResult: (Boolean) -> Unit) {
        thread {
            val result = try {
                dao.insert(TransactionEntity.fromTransaction(transaction))
                true
            } catch (t: Throwable) {
                t.printStackTrace()
                false
            }
            mainHandler.post {
                onResult(result)
            }
        }
    }

    fun close() {
    }
}
