package com.paynote.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.paynote.app.data.model.PaymentSource
import com.paynote.app.data.model.Transaction
import com.paynote.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class TransactionUiState(
    val transactions: List<Transaction> = emptyList(),
    val filter: PaymentSource? = null, // null = 全部
    val todayCount: Int = 0,
    val todayAmount: Double = 0.0,
    val weekCount: Int = 0,
    val weekAmount: Double = 0.0,
    val monthCount: Int = 0,
    val monthAmount: Double = 0.0,
    val isLoading: Boolean = true
)

@HiltViewModel
class TransactionViewModel @Inject constructor(
    application: Application,
    private val repository: TransactionRepository
) : AndroidViewModel(application) {

    private val _filter = MutableStateFlow<PaymentSource?>(null)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val uiState: StateFlow<TransactionUiState> = combine(
        repository.getAllTransactions(),
        _filter
    ) { all, filter ->
        val filtered = if (filter == null) all else all.filter { it.source == filter }
        val now = System.currentTimeMillis()
        val todayStart = getDayStart(0)
        val weekStart = getWeekStart()
        val monthStart = getMonthStart()

        TransactionUiState(
            transactions = filtered,
            filter = filter,
            todayCount = all.count { it.timestamp >= todayStart },
            todayAmount = all.filter { it.timestamp >= todayStart }.sumOf { it.amount },
            weekCount = all.count { it.timestamp >= weekStart },
            weekAmount = all.filter { it.timestamp >= weekStart }.sumOf { it.amount },
            monthCount = all.count { it.timestamp >= monthStart },
            monthAmount = all.filter { it.timestamp >= monthStart }.sumOf { it.amount },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionUiState(isLoading = true)
    )

    private val _isNotificationServiceEnabled = MutableStateFlow(false)
    val isNotificationServiceEnabled: StateFlow<Boolean> = _isNotificationServiceEnabled.asStateFlow()

    fun setFilter(source: PaymentSource?) {
        _filter.value = source
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun checkNotificationService() {
        val enabled = try {
            val componentName = android.content.ComponentName(
                getApplication(),
                com.paynote.app.service.PaymentNotificationListener::class.java
            )
            val manager = getApplication<Application>()
                .getSystemService(android.content.Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
            manager?.isNotificationListenerAccessGranted(componentName) ?: false
        } catch (e: Exception) {
            false
        }
        _isNotificationServiceEnabled.value = enabled
    }

    /**
     * 打开系统通知监听设置页
     */
    fun openNotificationAccessSettings() {
        val intent = android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            .let { android.content.Intent(it) }
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        getApplication<Application>().startActivity(intent)
    }

    private fun getDayStart(daysAgo: Int): Long {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun getWeekStart(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, getActualMinimum(Calendar.DAY_OF_WEEK))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun getMonthStart(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
