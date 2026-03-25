package com.cigarette.recorder.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.data.StatsData
import com.cigarette.recorder.ui.components.*
import com.cigarette.recorder.ui.theme.Primary
import com.cigarette.recorder.ui.viewmodel.RecordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: RecordViewModel,
    records: List<CigaretteRecord>,
    stats: StatsData,
    selectedYear: Int?,
    selectedMonth: Int?,
    selectedDay: Int?
) {
    val showAddDialog by viewModel.showAddRecordDialog.collectAsState()
    var showHintDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 顶部导航栏
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = { showHintDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = stringResource(R.string.hint_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.cigarette.recorder.ui.theme.Secondary,
                    titleContentColor = com.cigarette.recorder.ui.theme.TextLight,
                    actionIconContentColor = com.cigarette.recorder.ui.theme.TextLight
                )
            )

            // 内容区域（可滚动）
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    StatsCard(stats = stats)
                }

                item {
                    DateFilterSection(
                        selectedYear = selectedYear,
                        selectedMonth = selectedMonth,
                        selectedDay = selectedDay,
                        onYearSelected = { viewModel.setFilter(it, selectedMonth, selectedDay) },
                        onMonthSelected = { viewModel.setFilter(selectedYear, it, selectedDay) },
                        onDaySelected = { viewModel.setFilter(selectedYear, selectedMonth, it) },
                        onClearFilter = { viewModel.clearFilter() }
                    )
                }

                // 历史记录标题
                item {
                    Text(
                        text = stringResource(R.string.recent_records),
                        style = MaterialTheme.typography.titleMedium,
                        color = com.cigarette.recorder.ui.theme.Secondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // 记录列表
                items(records) { record ->
                    RecordItem(record = record)
                }
            }
        }

        // 底部弧形装饰
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            BottomArc()
            
            // 添加记录按钮（居中在弧形上方）
            AddRecordButton(
                onClick = { viewModel.showAddRecordDialog() },
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            )
        }

        // 添加记录弹窗
        AddRecordBottomSheet(
            isVisible = showAddDialog,
            onDismiss = { viewModel.hideAddRecordDialog() },
            onSave = { name, price, quantity, year, month, day ->
                viewModel.addRecord(name, price, quantity, year, month, day)
            }
        )

        if (showHintDialog) {
            AlertDialog(
                onDismissRequest = { showHintDialog = false },
                title = { Text(stringResource(R.string.hint_title)) },
                text = { Text(stringResource(R.string.hint_desc)) },
                containerColor = com.cigarette.recorder.ui.theme.DialogBackground,
                titleContentColor = com.cigarette.recorder.ui.theme.Secondary,
                textContentColor = com.cigarette.recorder.ui.theme.TextDark,
                confirmButton = {
                    TextButton(onClick = { showHintDialog = false }) {
                        Text(
                            text = stringResource(R.string.hint_ok),
                            color = com.cigarette.recorder.ui.theme.Accent
                        )
                    }
                }
            )
        }
    }
}

