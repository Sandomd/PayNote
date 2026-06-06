package com.paynote.app.data.model

/**
 * 支付来源枚举
 */
enum class PaymentSource(val displayName: String, val packageName: String) {
    WECHAT("微信", "com.tencent.mm"),
    ALIPAY("支付宝", "com.eg.android.AlipayGphone"),
    UNKNOWN("未知", "");

    companion object {
        fun fromPackageName(pkg: String): PaymentSource =
            entries.firstOrNull { it.packageName == pkg } ?: UNKNOWN
    }
}

/**
 * 通知原始数据的轻量封装，供解析器使用
 */
data class NotificationRaw(
    val packageName: String,
    var title: String?,
    var text: String?,
    val postTime: Long = System.currentTimeMillis()
)
