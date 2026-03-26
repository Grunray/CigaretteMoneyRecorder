package com.cigarette.recorder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cigarette.recorder.R
import com.cigarette.recorder.ui.theme.*
import com.cigarette.recorder.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSmokingCountBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onSave: (times: Int, year: Int, month: Int, day: Int) -> Unit
) {
    if (!isVisible) return

    var timesText by remember { mutableStateOf("1") }
    val cy = DateUtils.getCurrentYear()
    val cm = DateUtils.getCurrentMonth()
    val cd = DateUtils.getCurrentDay()
    var selectedYear by remember { mutableStateOf(cy) }
    var selectedMonth by remember { mutableStateOf(cm) }
    var selectedDay by remember { mutableStateOf(cd) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = DialogBackground)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.add_smoke_count),
                        style = MaterialTheme.typography.titleLarge,
                        color = Secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onDismiss) {
                        Text(text = "×", fontSize = 24.sp, color = TextDark)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = timesText,
                    onValueChange = { timesText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.smoke_times_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                YearMonthDayPickerBlock(
                    year = selectedYear,
                    month = selectedMonth,
                    day = selectedDay,
                    onYearChange = { selectedYear = it },
                    onMonthChange = { selectedMonth = it },
                    onDayChange = { selectedDay = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val t = timesText.toIntOrNull() ?: 0
                        if (t > 0) {
                            onSave(t, selectedYear, selectedMonth, selectedDay)
                            timesText = "1"
                            selectedYear = cy
                            selectedMonth = cm
                            selectedDay = cd
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.save_record),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun YearMonthDayPickerBlock(
    year: Int,
    month: Int,
    day: Int,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit
) {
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
                        .height(44.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedYear) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedYear,
                    onDismissRequest = { expandedYear = false }
                ) {
                    yearOptions.forEach { y ->
                        DropdownMenuItem(
                            text = { Text(y.toString()) },
                            onClick = {
                                onYearChange(y)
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
                        .height(44.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMonth) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedMonth,
                    onDismissRequest = { expandedMonth = false }
                ) {
                    monthOptions.forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m}${stringResource(R.string.month)}") },
                            onClick = {
                                onMonthChange(m)
                                expandedMonth = false
                            }
                        )
                    }
                }
            }
        }

        val daysList = remember(year, month) { DateUtils.getDaysList(month, year) }
        LaunchedEffect(year, month, day) {
            val maxD = daysList.maxOrNull() ?: return@LaunchedEffect
            if (day > maxD) onDayChange(maxD)
        }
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
                        .height(44.dp)
                        .menuAnchor(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedDay,
                    onDismissRequest = { expandedDay = false }
                ) {
                    daysList.forEach { d ->
                        DropdownMenuItem(
                            text = { Text("${d}${stringResource(R.string.day)}") },
                            onClick = {
                                onDayChange(d)
                                expandedDay = false
                            }
                        )
                    }
                }
            }
        }
    }
}
