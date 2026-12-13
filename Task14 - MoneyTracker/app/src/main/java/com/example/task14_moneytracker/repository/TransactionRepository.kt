package com.example.task14_moneytracker.repository

import com.example.task14_moneytracker.database.MoneyTrackerDbHelper
import com.example.task14_moneytracker.model.MoneyTransaction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface TransactionRepository {
    suspend fun getAllTransactions(): List<MoneyTransaction>
    suspend fun saveTransaction(transaction: MoneyTransaction)
    suspend fun deleteTransaction(id: Long)
    suspend fun resetSeedData()
}

class SqliteTransactionRepository(
    private val dbHelper: MoneyTrackerDbHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TransactionRepository {

    override suspend fun getAllTransactions(): List<MoneyTransaction> = withContext(ioDispatcher) {
        dbHelper.getAllTransactions()
    }

    override suspend fun saveTransaction(transaction: MoneyTransaction) = withContext(ioDispatcher) {
        if (transaction.id <= 0L) {
            dbHelper.insertTransaction(transaction)
        } else {
            dbHelper.updateTransaction(transaction)
        }
        Unit
    }

    override suspend fun deleteTransaction(id: Long) = withContext(ioDispatcher) {
        dbHelper.deleteTransaction(id)
        Unit
    }

    override suspend fun resetSeedData() = withContext(ioDispatcher) {
        dbHelper.resetToSeedData()
    }
}
