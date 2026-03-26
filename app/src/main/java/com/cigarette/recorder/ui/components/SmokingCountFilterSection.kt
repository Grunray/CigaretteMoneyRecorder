package com.cigarette.recorder.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.AccentGradientEnd
import com.cigarette.recorder.ui.theme.GrayLight
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.ui.theme.TextLight
import com.cigarette.recorder.ui.viewmodel.RecordViewModel
import com.cigarette.recorder.ui.viewmodel.SmokeFilterMode
import com.cigarette.recorder.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmokingCountFilterSection(viewModel: RecordViewModel) {
    val mode by viewModel.smokeFilterMode.collectAsState()
    val daysBack by viewModel.smokeSimpleDaysBack.collectAsState()
    val sey by viewModel.smokeSimpleEndY.collectAsState()
    val sem by viewModel.smokeSimpleEndM.collectAsState()
    val sed by viewModel.smokeSimpleEndD.collectAsState()
    val dsy by viewModel.smokeDetailStartY.collectAsState()
    val dsm by viewModel.smokeDetailStartM.collectAsState()
    val dsd by viewModel.smokeDetailStartD.collectAsState()
    val dey by viewModel.smokeDetailEndY.collectAsState()
    val dem by viewModel.smokeDetailEndM.collectAsState()
    val ded by viewModel.smokeDetailEndD.collectAsState()

    var daysText by remember(daysBack) { mutableStateOf(daysBack.toString()) }
    LaunchedEffect(daysBack) {
        daysText = daysBack.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.filter_smoke_counts),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Secondary,
                modifier = Modifier.weight(1f)
            )
            FilterModeSegment(
                mode = mode,
                onModeChange = { viewModel.setSmokeFilterMode(it) },
                modifier = Modifier.width(140.dp)
            )
            IconButton(onClick = { viewModel.clearSmokeFilter() }) {
                Icon(
                    imageVector = Icons.Outlined.Backspace,
                    contentDescription = stringResource(R.string.clear_filter),
                    tint = Secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (mode) {
            SmokeFilterMode.SIMPLE -> {
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { t ->
                        if (t.isEmpty() || t.all { it.isDigit() }) {
                            daysText = t
                            t.toIntOrNull()?.let { viewModel.setSmokeSimpleDaysBack(it) }
                        }
                    },
                    label = { Text(stringResource(R.string.days_ago_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodySmall,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Secondary
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.until_date_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = Secondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                YearMonthDayRow(
                    year = sey,
                    month = sem,
                    day = sed,
                    onYear = { viewModel.setSmokeSimpleEndDate(it, sem, sed) },
                    onMonth = { viewModel.setSmokeSimpleEndDate(sey, it, sed) },
                    onDay = { viewModel.setSmokeSimpleEndDate(sey, sem, it) }
                )
            }

            SmokeFilterMode.DETAIL -> {
                Text(
                    text = stringResource(R.string.range_start_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = Secondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                YearMonthDayRow(
                    year = dsy,
                    month = dsm,
                    day = dsd,
                    onYear = { viewModel.setSmokeDetailStartDate(it, dsm, dsd) },
                    onMonth = { viewModel.setSmokeDetailStartDate(dsy, it, dsd) },
                    onDay = { viewModel.setSmokeDetailStartDate(dsy, dsm, it) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.range_end_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = Secondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                YearMonthDayRow(
                    year = dey,
                    month = dem,
                    day = ded,
                    onYear = { viewModel.setSmokeDetailEndDate(it, dem, ded) },
                    onMonth = { viewModel.setSmokeDetailEndDate(dey, it, ded) },
                    onDay = { viewModel.setSmokeDetailEndDate(dey, dem, it) }
                )
            }
        }
    }
}

@Composable
private fun FilterModeSegment(
    mode: SmokeFilterMode,
    onModeChange: (SmokeFilterMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        SmokeFilterMode.SIMPLE to stringResource(R.string.mode_simple),
        SmokeFilterMode.DETAIL to stringResource(R.string.mode_detail)
    )
    BoxWithConstraints(modifier = modifier.height(28.dp)) {
        val tabWidth = maxWidth / tabs.size
        val index = tabs.indexOfFirst { it.first == mode }.coerceAtLeast(0)
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * index,
            label = "smokeModeIndicator"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GrayLight.copy(alpha = 0.55f), shape = MaterialTheme.shapes.small)
                .padding(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { i, (m, title) ->
                    val active = mode == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                brush = if (active) Brush.horizontalGradient(listOf(Accent, AccentGradientEnd))
                                else Brush.horizontalGradient(listOf(GrayLight, GrayLight)),
                                shape = MaterialTheme.shapes.small
                            )
                            .clickable { onModeChange(m) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) TextLight else Secondary,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                    if (i != tabs.lastIndex) Spacer(modifier = Modifier.width(2.dp))
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .padding(horizontal = 6.dp)
                .height(2.dp)
                .background(Accent, shape = MaterialTheme.shapes.small)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YearMonthDayRow(
    year: Int,
    month: Int,
    day: Int,
    onYear: (Int) -> Unit,
    onMonth: (Int) -> Unit,
    onDay: (Int) -> Unit
) {
    LaunchedEffect(year, month, day) {
        val list = DateUtils.getDaysList(month, year)
        val maxD = list.maxOrNull() ?: return@LaunchedEffect
        if (day > maxD) onDay(maxD)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val yearOptions = remember { DateUtils.getYearsList() }
        var expandedYear by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            ExposedDropdownMenuBox(
                expanded = expandedYear,
                onExpandedChange = { expandedYear = !expandedYear }
            ) {
                OutlinedTextField(
                    value = year.toString(),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Secondary
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedYear,
                    onDismissRequest = { expandedYear = false }
                ) {
                    yearOptions.forEach { y ->
                        DropdownMenuItem(
                            text = { Text(y.toString()) },
                            onClick = {
                                onYear(y)
                                expandedYear = false
                            }
                        )
                    }
                }
            }
        }

        val monthOptions = remember { DateUtils.getMonthsList() }
        var expandedMonth by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            ExposedDropdownMenuBox(
                expanded = expandedMonth,
                onExpandedChange = { expandedMonth = !expandedMonth }
            ) {
                OutlinedTextField(
                    value = "${month}${stringResource(R.string.month)}",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Secondary
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedMonth,
                    onDismissRequest = { expandedMonth = false }
                ) {
                    monthOptions.forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m}${stringResource(R.string.month)}") },
                            onClick = {
                                onMonth(m)
                                expandedMonth = false
                            }
                        )
                    }
                }
            }
        }

        val daysList = remember(year, month) { DateUtils.getDaysList(month, year) }
        val safeDay = day.coerceIn(1, daysList.maxOrNull() ?: 28)
        var expandedDay by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            ExposedDropdownMenuBox(
                expanded = expandedDay,
                onExpandedChange = { expandedDay = !expandedDay }
            ) {
                OutlinedTextField(
                    value = "${safeDay}${stringResource(R.string.day)}",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Secondary
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedDay,
                    onDismissRequest = { expandedDay = false }
                ) {
                    daysList.forEach { d ->
                        DropdownMenuItem(
                            text = { Text("${d}${stringResource(R.string.day)}") },
                            onClick = {
                                onDay(d)
                                expandedDay = false
                            }
                        )
                    }
                }
            }
        }
    }
}
