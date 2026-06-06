package com.paynote.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.paynote.app.data.db.AppDatabase
import com.paynote.app.data.db.TransactionDao
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.model.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Room DAO 单元测试（需要 Android 环境）
 * 在本地运行: ./gradlew testDebugUnitTest
 */
@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
        dao = database.transactionDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `insert and query transactions`() = runBlocking {
        val t1 = Transaction(
            amount = 25.0,
            merchant = "老王小店",
            source = PaymentSource.WECHAT,
            timestamp = System.currentTimeMillis()
        )
        val t2 = Transaction(
            amount = 50.0,
            merchant = "张三",
            source = PaymentSource.ALIPAY,
            timestamp = System.currentTimeMillis()
        )

        dao.insert(t1)
        dao.insert(t2)

        val all = dao.getAllTransactions().first()
        assertEquals(2, all.size)
    }

    @Test
    fun `filter by source`() = runBlocking {
        val t1 = Transaction(
            amount = 25.0,
            merchant = "老王小店",
            source = PaymentSource.WECHAT
        )
        val t2 = Transaction(
            amount = 50.0,
            merchant = "张三",
            source = PaymentSource.ALIPAY
        )

        dao.insert(t1)
        dao.insert(t2)

        val wechat = dao.getTransactionsBySource(PaymentSource.WECHAT).first()
        assertEquals(1, wechat.size)
        assertEquals("老王小店", wechat[0].merchant)

        val alipay = dao.getTransactionsBySource(PaymentSource.ALIPAY).first()
        assertEquals(1, alipay.size)
        assertEquals("张三", alipay[0].merchant)
    }

    @Test
    fun `delete transaction`() = runBlocking {
        val id = dao.insert(
            Transaction(amount = 25.0, merchant = "测试商户", source = PaymentSource.WECHAT)
        )
        assertEquals(1, dao.getAllTransactions().first().size)

        dao.deleteById(id)
        assertTrue(dao.getAllTransactions().first().isEmpty())
    }

    @Test
    fun `transactions ordered by timestamp desc`() = runBlocking {
        val old = Transaction(
            amount = 10.0,
            merchant = "旧交易",
            source = PaymentSource.WECHAT,
            timestamp = 1000L
        )
        val recent = Transaction(
            amount = 20.0,
            merchant = "新交易",
            source = PaymentSource.WECHAT,
            timestamp = 2000L
        )

        dao.insert(old)
        dao.insert(recent)

        val all = dao.getAllTransactions().first()
        assertEquals("新交易", all[0].merchant)
    }
}
