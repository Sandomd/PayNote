package com.paynote.app.service

import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.room.Room
import com.paynote.app.data.db.AppDatabase
import com.paynote.app.data.model.NotificationRaw
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.repository.TransactionRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 通知监听服务 — 实时抓取微信/支付宝支付通知
 *
 * 用户需要手动在系统设置中开启「通知读取权限」
 * 设置路径：设置 → 应用 → 特殊权限 → 通知读取权限
 */
@AndroidEntryPoint
class PaymentNotificationListener : NotificationListenerService() {

    @Inject
    lateinit var repository: TransactionRepository

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d(TAG, "通知监听服务已连接")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.d(TAG, "通知监听服务已断开")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val source = PaymentSource.fromPackageName(packageName)
        if (source == PaymentSource.UNKNOWN) {
            Log.d(TAG, "忽略非支付应用通知: $packageName")
            return
        }

        Log.d(TAG, "收到支付通知: $packageName")

        val extras = sbn.notification.extras
        val title = extras.getString(android.app.Notification.EXTRA_TITLE, "")
        val text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            sbn.notification.extras.getCharSequence(
                android.app.Notification.EXTRA_TEXT
            )?.toString() ?: ""
        } else {
            extras.getString(android.app.Notification.EXTRA_TEXT, "")
        }

        val raw = NotificationRaw(
            packageName = packageName,
            title = title,
            text = text,
            postTime = sbn.postTime
        )

        val parsed = NotificationParser.parse(raw)
        if (parsed == null) {
            Log.w(TAG, "无法解析通知内容: title=$title, text=$text")
            return
        }

        // 检查重复（30秒内相同来源+商户不重复写入）
        try {
            val isDuplicate = runBlockingIfNeeded {
                repository.hasDuplicate(
                    source = parsed.source,
                    merchant = parsed.merchant
                )
            }
            if (isDuplicate) {
                Log.d(TAG, "检测到重复通知，已跳过: ${parsed.merchant} ¥${parsed.amount}")
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "去重检查失败", e)
        }

        // 写入数据库
        try {
            runBlockingIfNeeded {
                repository.insert(parsed)
            }
            Log.i(TAG, "已记录交易: ${parsed.source.displayName} ${parsed.merchant} ¥${parsed.amount}")
        } catch (e: Exception) {
            Log.e(TAG, "保存交易记录失败", e)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        // 不需要处理移除事件
    }

    /**
     * 在 NotificationListenerService 中运行挂起函数需要用 runBlocking
     * 因为 onNotificationPosted 在 binder 线程池中调用
     */
    private fun <T> runBlockingIfNeeded(block: suspend () -> T): T {
        return kotlinx.coroutines.runBlocking {
            block()
        }
    }

    companion object {
        private const val TAG = "PaymentNotifyListener"
    }
}
