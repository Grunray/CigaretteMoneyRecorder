package com.cigarette.recorder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFilterSection(
    selectedYear: Int?,
    selectedMonth: Int?,
    selectedDay: Int?,
    onYearSelected: (Int?) -> Unit,
    onMonthSelected: (Int?) -> Unit,
    onDaySelected: (Int?) -> Unit,
    onClearFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.filter_records),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Secondary
            )
            IconButton(onClick = onClearFilter) {
                Icon(
                    imageVector = Icons.Outlined.Backspace,
                    contentDescription = stringResource(R.string.clear_filter),
                    tint = Secondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 年份选择
            val yearOptions = remember { listOf<Int?>(null) + DateUtils.getYearsList() }
            val allYearText = stringResource(R.string.all_year)
            val yearDisplayText = remember(yearOptions, allYearText) { 
                yearOptions.map { it?.toString() ?: allYearText } 
            }
            
            var expandedYear by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = expandedYear,
                    onExpandedChange = { expandedYear = !expandedYear }
                ) {
                    OutlinedTextField(
                        value = selectedYear?.toString() ?: stringResource(R.string.all_year),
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
                        yearOptions.forEachIndexed { index, year ->
                            DropdownMenuItem(
                                text = { Text(yearDisplayText[index]) },
                                onClick = {
                                    onYearSelected(year)
                                    expandedYear = false
                                }
                            )
                        }
                    }
                }
            }
            
            // 月份选择
            val monthOptions = remember { listOf<Int?>(null) + DateUtils.getMonthsList() }
            val monthText = stringResource(R.string.month)
            val allMonthText = stringResource(R.string.all_month)
            val monthDisplayText = remember(monthOptions, monthText, allMonthText) { 
                monthOptions.map { 
                    it?.let { "${it}${monthText}" } ?: allMonthText 
                } 
            }
            
            var expandedMonth by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = expandedMonth,
                    onExpandedChange = { expandedMonth = !expandedMonth }
                ) {
                    OutlinedTextField(
                        value = selectedMonth?.let { "${it}${stringResource(R.string.month)}" } 
                            ?: stringResource(R.string.all_month),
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
                        monthOptions.forEachIndexed { index, month ->
                            DropdownMenuItem(
                                text = { Text(monthDisplayText[index]) },
                                onClick = {
                                    onMonthSelected(month)
                                    expandedMonth = false
                                }
                            )
                        }
                    }
                }
            }
            
            // 日期选择
            val daysList = remember(selectedYear, selectedMonth) {
                if (selectedYear != null && selectedMonth != null) {
                    DateUtils.getDaysList(selectedMonth, selectedYear)
                } else {
                    (1..31).toList()
                }
            }
            val dayOptions = remember(daysList) { listOf<Int?>(null) + daysList }
            val dayText = stringResource(R.string.day)
            val allDayText = stringResource(R.string.all_day)
            val dayDisplayText = remember(dayOptions, dayText, allDayText) { 
                dayOptions.map { 
                    it?.let { "${it}${dayText}" } ?: allDayText 
                } 
            }
            
            var expandedDay by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = expandedDay,
                    onExpandedChange = { expandedDay = !expandedDay }
                ) {
                    OutlinedTextField(
                        value = selectedDay?.let { "${it}${stringResource(R.string.day)}" } 
                            ?: stringResource(R.string.all_day),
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
                        dayOptions.forEachIndexed { index, day ->
                            DropdownMenuItem(
                                text = { Text(dayDisplayText[index]) },
                                onClick = {
                                    onDaySelected(day)
                                    expandedDay = false
                                }
                            )
                        }
                    }
                }
            }
            
        }
    }
}

