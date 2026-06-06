package com.paynote.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 交易记录实体
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val merchant: String,
    val source: PaymentSource,
    val timestamp: Long = System.currentTimeMillis(),
    val rawTitle: String = "",
    val rawText: String = "",
    val category: String? = null,
    val note: String? = null
)
