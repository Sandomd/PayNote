package com.paynote.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE source = :source ORDER BY timestamp DESC")
    fun getTransactionsBySource(source: PaymentSource): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :since")
    fun countTransactionsSince(since: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE timestamp >= :since")
    fun totalAmountSince(since: Long): Flow<Double>

    @Query("SELECT * FROM transactions WHERE timestamp > :since ORDER BY timestamp DESC")
    fun getTransactionsSince(since: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE source = :source AND merchant = :merchant AND timestamp > :since ORDER BY timestamp DESC LIMIT 1")
    suspend fun findRecentDuplicate(
        source: PaymentSource,
        merchant: String,
        since: Long
    ): Transaction?
}
