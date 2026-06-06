package com.paynote.app.service

import com.paynote.app.data.model.NotificationRaw
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.model.Transaction

/**
 * 解析通知内容，提取交易金额和商户名
 */
object NotificationParser {

    // 金额正则：匹配 ¥ / ￥ 开头的金额
    private val AMOUNT_REGEX = Regex("""[¥￥]\s*(\d{1,8}(?:\.\d{1,2})?)""")

    // 微信商户名常见前缀
    private val WECHAT_MERCHANT_PREFIXES = listOf(
        "收款方", "商户", "向", "转账给"
    )

    // 支付宝商户名常见前缀
    private val ALIPAY_MERCHANT_PREFIXES = listOf(
        "收款方", "商户", "转账给", "向", "付款给"
    )

    /**
     * 解析一条通知，返回 Transaction，解析失败返回 null
     */
    fun parse(raw: NotificationRaw): Transaction? {
        val source = PaymentSource.fromPackageName(raw.packageName)
        if (source == PaymentSource.UNKNOWN) return null

        val text = (raw.title ?: "") + " " + (raw.text ?: "")
        val amount = extractAmount(text) ?: return null
        val merchant = extractMerchant(text, source) ?: "未知商户"

        return Transaction(
            amount = amount,
            merchant = merchant,
            source = source,
            timestamp = raw.postTime,
            rawTitle = raw.title ?: "",
            rawText = raw.text ?: ""
        )
    }

    /**
     * 从文本中提取金额
     */
    fun extractAmount(text: String): Double? {
        return AMOUNT_REGEX.find(text)?.groupValues?.get(1)?.toDoubleOrNull()
    }

    /**
     * 从文本中提取商户名
     */
    fun extractMerchant(text: String, source: PaymentSource): String? {
        val prefixes = when (source) {
            PaymentSource.WECHAT -> WECHAT_MERCHANT_PREFIXES
            PaymentSource.ALIPAY -> ALIPAY_MERCHANT_PREFIXES
            else -> return null
        }

        // 尝试匹配 "prefix: xxx" 或 "prefix xxx"
        for (prefix in prefixes) {
            // 匹配 "prefix xxx" — 取冒号/空格后的内容直到下一个标点或结束
            val pattern = Regex("""${Regex.escape(prefix)}[\s:：]+([^\s，。,\.!！\d]{2,20})""")
            val match = pattern.find(text)
            if (match != null) {
                return match.groupValues[1].trim()
            }
        }

        // 兜底：支付宝通知中 "xxx 向你付款" 等
        if (source == PaymentSource.ALIPAY) {
            val alipayPattern = Regex("""([\u4e00-\u9fa5]{2,10})\s*向你付款""")
            val match = alipayPattern.find(text)
            if (match != null) return match.groupValues[1].trim()
        }

        return null
    }
}
