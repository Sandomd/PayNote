package com.paynote.app.data.repository

import com.paynote.app.data.db.TransactionDao
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {

    fun getAllTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions()

    fun getTransactionsBySource(source: PaymentSource): Flow<List<Transaction>> =
        transactionDao.getTransactionsBySource(source)

    suspend fun insert(transaction: Transaction): Long =
        transactionDao.insert(transaction)

    suspend fun deleteById(id: Long) =
        transactionDao.deleteById(id)

    fun countTransactionsSince(since: Long): Flow<Int> =
        transactionDao.countTransactionsSince(since)

    fun totalAmountSince(since: Long): Flow<Double> =
        transactionDao.totalAmountSince(since)

    fun getTransactionsSince(since: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsSince(since)

    suspend fun hasDuplicate(
        source: PaymentSource,
        merchant: String,
        windowMs: Long = 30_000L
    ): Boolean {
        val existing = transactionDao.findRecentDuplicate(
            source = source,
            merchant = merchant,
            since = System.currentTimeMillis() - windowMs
        )
        return existing != null
    }
}
