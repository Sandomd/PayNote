package com.paynote.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paynote.app.ui.screen.PermissionGuideScreen
import com.paynote.app.ui.screen.StatisticsCard
import com.paynote.app.ui.screen.StatisticsData
import com.paynote.app.ui.screen.TransactionListScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TransactionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val isPermissionGranted by viewModel.isNotificationServiceEnabled.collectAsState()

    // 首次进入检查权限
    LaunchedEffect(Unit) {
        viewModel.checkNotificationService()
    }

    if (!isPermissionGranted) {
        PermissionGuideScreen(
            onOpenSettings = { viewModel.openNotificationAccessSettings() },
            onCheckPermission = { viewModel.checkNotificationService() }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "PayNote",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 统计卡片
                StatisticsCard(
                    statistics = StatisticsData(
                        todayCount = uiState.todayCount,
                        todayAmount = uiState.todayAmount,
                        weekCount = uiState.weekCount,
                        weekAmount = uiState.weekAmount,
                        monthCount = uiState.monthCount,
                        monthAmount = uiState.monthAmount
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 交易列表
                TransactionListScreen(
                    transactions = uiState.transactions,
                    currentFilter = uiState.filter,
                    onFilterChange = { viewModel.setFilter(it) },
                    onDelete = { viewModel.deleteTransaction(it) },
                    onRefresh = { viewModel.checkNotificationService() }
                )
            }
        }
    }
}
