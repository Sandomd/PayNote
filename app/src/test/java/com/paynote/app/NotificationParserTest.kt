package com.paynote.app

import com.paynote.app.data.model.NotificationRaw
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.service.NotificationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * 通知解析器单元测试
 */
class NotificationParserTest {

    // ── 金额提取 ──

    @Test
    fun `extractAmount - simple amount`() {
        val result = NotificationParser.extractAmount("¥25.00")
        assertEquals(25.00, result!!, 0.001)
    }

    @Test
    fun `extractAmount - integer amount`() {
        val result = NotificationParser.extractAmount("¥100")
        assertEquals(100.0, result!!, 0.001)
    }

    @Test
    fun `extractAmount - full-width yen sign`() {
        val result = NotificationParser.extractAmount("￥50")
        assertEquals(50.0, result!!, 0.001)
    }

    @Test
    fun `extractAmount - amount in text`() {
        val result = NotificationParser.extractAmount("收款方: 老王小店 ¥25.00")
        assertEquals(25.00, result!!, 0.001)
    }

    @Test
    fun `extractAmount - no amount`() {
        val result = NotificationParser.extractAmount("收款方: 老王小店")
        assertNull(result)
    }

    // ── 商户提取 ──

    @Test
    fun `extractMerchant - wechat prefix`() {
        val result = NotificationParser.extractMerchant(
            "收款方: 老王小店 ¥25.00",
            PaymentSource.WECHAT
        )
        assertEquals("老王小店", result)
    }

    @Test
    fun `extractMerchant - alipay prefix`() {
        val result = NotificationParser.extractMerchant(
            "张三 向你付款 ¥50.00",
            PaymentSource.ALIPAY
        )
        assertEquals("张三", result)
    }

    @Test
    fun `extractMerchant - unknown source`() {
        val result = NotificationParser.extractMerchant("test", PaymentSource.UNKNOWN)
        assertNull(result)
    }

    // ── 完整解析 ──

    @Test
    fun `parse - wechat notification`() {
        val raw = NotificationRaw(
            packageName = "com.tencent.mm",
            title = "微信支付",
            text = "收款方: 老王小店\n¥25.00"
        )
        val transaction = NotificationParser.parse(raw)
        assertNotNull(transaction)
        assertEquals(25.00, transaction!!.amount, 0.001)
        assertEquals("老王小店", transaction.merchant)
        assertEquals(PaymentSource.WECHAT, transaction.source)
    }

    @Test
    fun `parse - alipay notification`() {
        val raw = NotificationRaw(
            packageName = "com.eg.android.AlipayGphone",
            title = "支付宝",
            text = "张三向你付款 ¥50.00"
        )
        val transaction = NotificationParser.parse(raw)
        assertNotNull(transaction)
        assertEquals(50.00, transaction!!.amount, 0.001)
        assertEquals("张三", transaction.merchant)
        assertEquals(PaymentSource.ALIPAY, transaction.source)
    }

    @Test
    fun `parse - unknown package`() {
        val raw = NotificationRaw(
            packageName = "com.example.other",
            title = "通知",
            text = "¥100.00"
        )
        val transaction = NotificationParser.parse(raw)
        assertNull(transaction)
    }

    @Test
    fun `parse - no amount in text`() {
        val raw = NotificationRaw(
            packageName = "com.tencent.mm",
            title = "微信",
            text = "收款通知"
        )
        val transaction = NotificationParser.parse(raw)
        assertNull(transaction)
    }
}
