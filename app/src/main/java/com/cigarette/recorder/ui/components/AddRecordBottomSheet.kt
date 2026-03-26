package com.cigarette.recorder.ui.components

import androidx.compose.foundation.background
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
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.ui.theme.*
import com.cigarette.recorder.util.DateUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordBottomSheet(
    isVisible: Boolean,
    initialRecord: CigaretteRecord? = null,
    onDismiss: () -> Unit,
    onSave: (existingId: Long?, String, Float, Int, Int, Int, Int) -> Unit
) {
    if (!isVisible) return

    var cigaretteName by remember { mutableStateOf("") }
    var totalPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    
    val currentYear = DateUtils.getCurrentYear()
    val currentMonth = DateUtils.getCurrentMonth()
    val currentDay = DateUtils.getCurrentDay()
    
    var selectedYear by remember { mutableStateOf(currentYear) }
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    var selectedDay by remember { mutableStateOf(currentDay) }

    LaunchedEffect(isVisible, initialRecord) {
        if (!isVisible) return@LaunchedEffect
        val r = initialRecord
        if (r != null) {
            cigaretteName = r.cigaretteName
            totalPrice = r.totalPrice.toString()
            quantity = r.quantity.toString()
            val cal = Calendar.getInstance().apply { timeInMillis = r.date }
            selectedYear = cal.get(Calendar.YEAR)
            selectedMonth = cal.get(Calendar.MONTH) + 1
            selectedDay = cal.get(Calendar.DAY_OF_MONTH)
        } else {
            cigaretteName = ""
            totalPrice = ""
            quantity = "1"
            selectedYear = currentYear
            selectedMonth = currentMonth
            selectedDay = currentDay
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = DialogBackground
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // 标题栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (initialRecord != null) R.string.edit_record else R.string.add_record
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = Secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onDismiss) {
                        Text(
                            text = "×",
                            fontSize = 24.sp,
                            color = TextDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 烟名输入
                OutlinedTextField(
                    value = cigaretteName,
                    onValueChange = { cigaretteName = it },
                    label = { Text(stringResource(R.string.cigarette_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 总金额输入
                OutlinedTextField(
                    value = totalPrice,
                    onValueChange = { totalPrice = it },
                    label = { Text(stringResource(R.string.total_price)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 数量输入
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text(stringResource(R.string.count)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = GrayMedium
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 日期选择
                Text(
                    text = stringResource(R.string.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 年份选择
                    val yearOptions = DateUtils.getYearsList()
                    var expandedYear by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedYear,
                            onExpandedChange = { expandedYear = !expandedYear }
                        ) {
                            OutlinedTextField(
                                value = selectedYear.toString(),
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
                                yearOptions.forEach { year ->
                                    DropdownMenuItem(
                                        text = { Text("${year}${stringResource(R.string.year)}") },
                                        onClick = {
                                            selectedYear = year
                                            expandedYear = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 月份选择
                    val monthOptions = DateUtils.getMonthsList()
                    var expandedMonth by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedMonth,
                            onExpandedChange = { expandedMonth = !expandedMonth }
                        ) {
                            OutlinedTextField(
                                value = "${selectedMonth}${stringResource(R.string.month)}",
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
                                monthOptions.forEach { month ->
                                    DropdownMenuItem(
                                        text = { Text("${month}${stringResource(R.string.month)}") },
                                        onClick = {
                                            selectedMonth = month
                                            expandedMonth = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 日期选择
                    val daysList = remember(selectedYear, selectedMonth) {
                        DateUtils.getDaysList(selectedMonth, selectedYear)
                    }
                    var expandedDay by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedDay,
                            onExpandedChange = { expandedDay = !expandedDay }
                        ) {
                            OutlinedTextField(
                                value = "${selectedDay}${stringResource(R.string.day)}",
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
                                daysList.forEach { day ->
                                    DropdownMenuItem(
                                        text = { Text("${day}${stringResource(R.string.day)}") },
                                        onClick = {
                                            selectedDay = day
                                            expandedDay = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 保存按钮
                Button(
                    onClick = {
                        val price = totalPrice.toFloatOrNull() ?: 0f
                        val qty = quantity.toIntOrNull() ?: 1
                        if (cigaretteName.isNotBlank() && price > 0 && qty > 0) {
                            onSave(
                                initialRecord?.id,
                                cigaretteName,
                                price,
                                qty,
                                selectedYear,
                                selectedMonth,
                                selectedDay
                            )
                            cigaretteName = ""
                            totalPrice = ""
                            quantity = "1"
                            selectedYear = currentYear
                            selectedMonth = currentMonth
                            selectedDay = currentDay
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent
                    ),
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

