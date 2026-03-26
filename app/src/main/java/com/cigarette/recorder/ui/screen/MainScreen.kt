package com.cigarette.recorder.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.data.StatsData
import com.cigarette.recorder.ui.components.*
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.AccentGradientEnd
import com.cigarette.recorder.ui.theme.GrayLight
import com.cigarette.recorder.ui.theme.Primary
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.ui.theme.TextDark
import com.cigarette.recorder.ui.theme.TextLight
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
    val editingCigaretteRecord by viewModel.editingCigaretteRecord.collectAsState()
    val showSmokeDialog by viewModel.showAddSmokingDialog.collectAsState()
    var showHintDialog by remember { mutableStateOf(false) }
    var activeTabIndex by rememberSaveable { mutableIntStateOf(0) }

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

            TopSwitchTabs(
                activeTabIndex = activeTabIndex,
                onTabSelected = { activeTabIndex = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
            )

            if (activeTabIndex == 0) {
                // 烟钱页（原主界面）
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

                    item {
                        Text(
                            text = stringResource(R.string.recent_records),
                            style = MaterialTheme.typography.titleMedium,
                            color = Secondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    items(records, key = { it.id }) { record ->
                        RecordItemWithContextMenu(
                            record = record,
                            onEdit = { viewModel.startEditCigaretteRecord(it) },
                            onDelete = { viewModel.deleteRecord(it) }
                        )
                    }
                }
            } else {
                SmokingCountTabContent(
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }

        if (activeTabIndex == 0 || activeTabIndex == 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                BottomArc()
                if (activeTabIndex == 0) {
                    AddRecordButton(
                        onClick = { viewModel.showAddRecordDialog() },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                } else {
                    AddRecordButton(
                        onClick = { viewModel.quickAddSmokingCountOnceToday() },
                        onLongClick = { viewModel.showAddSmokingDialog() },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                }
            }
        }

        // 添加记录弹窗
        AddRecordBottomSheet(
            isVisible = showAddDialog,
            initialRecord = editingCigaretteRecord,
            onDismiss = { viewModel.hideAddRecordDialog() },
            onSave = { existingId, name, price, quantity, year, month, day ->
                viewModel.saveCigaretteRecord(
                    existingId,
                    name,
                    price,
                    quantity,
                    year,
                    month,
                    day
                )
            }
        )

        AddSmokingCountBottomSheet(
            isVisible = showSmokeDialog,
            onDismiss = { viewModel.hideAddSmokingDialog() },
            onSave = { times, year, month, day ->
                viewModel.addSmokingCount(times, year, month, day)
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

@Composable
private fun TopSwitchTabs(
    activeTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("烟钱", "次数")
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(targetValue = tabWidth * activeTabIndex, label = "tabIndicator")

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GrayLight.copy(alpha = 0.55f), shape = MaterialTheme.shapes.medium)
                .padding(3.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, title ->
                    val isActive = index == activeTabIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                brush = if (isActive) Brush.horizontalGradient(listOf(Accent, AccentGradientEnd))
                                else Brush.horizontalGradient(listOf(GrayLight, GrayLight)),
                                shape = MaterialTheme.shapes.medium
                            )
                            .clickable { onTabSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isActive) TextLight else Secondary,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                    if (index != tabs.lastIndex) Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .padding(horizontal = 8.dp)
                .height(2.dp)
                .background(Accent, shape = MaterialTheme.shapes.small)
        )
    }
}

