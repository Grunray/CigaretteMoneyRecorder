package com.cigarette.recorder.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.data.StatsData
import com.cigarette.recorder.repository.RecordRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class RecordViewModel(private val repository: RecordRepository) : ViewModel() {
    
    // 筛选条件
    private val _selectedYear = MutableStateFlow<Int?>(null)
    private val _selectedMonth = MutableStateFlow<Int?>(null)
    private val _selectedDay = MutableStateFlow<Int?>(null)
    
    val selectedYear: StateFlow<Int?> = _selectedYear.asStateFlow()
    val selectedMonth: StateFlow<Int?> = _selectedMonth.asStateFlow()
    val selectedDay: StateFlow<Int?> = _selectedDay.asStateFlow()
    
    // 记录列表
    val records: StateFlow<List<CigaretteRecord>> = combine(
        _selectedYear,
        _selectedMonth,
        _selectedDay
    ) { year, month, day ->
        Triple(year, month, day)
    }.flatMapLatest { (year, month, day) ->
        if (year == null && month == null && day == null) {
            repository.getAllRecords()
        } else {
            repository.getFilteredRecords(year, month, day)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    // 统计数据
    val stats: StateFlow<StatsData> = records.map { records ->
        StatsData.calculate(records)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsData()
    )
    
    // 添加记录弹窗状态
    private val _showAddRecordDialog = MutableStateFlow(false)
    val showAddRecordDialog: StateFlow<Boolean> = _showAddRecordDialog.asStateFlow()
    
    fun setFilter(year: Int?, month: Int?, day: Int?) {
        _selectedYear.value = year
        _selectedMonth.value = month
        _selectedDay.value = day
    }
    
    fun clearFilter() {
        _selectedYear.value = null
        _selectedMonth.value = null
        _selectedDay.value = null
    }
    
    fun showAddRecordDialog() {
        _showAddRecordDialog.value = true
    }
    
    fun hideAddRecordDialog() {
        _showAddRecordDialog.value = false
    }
    
    fun addRecord(
        cigaretteName: String,
        totalPrice: Float,
        quantity: Int,
        year: Int,
        month: Int,
        day: Int
    ) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12) // 默认中午12点
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            
            val record = CigaretteRecord(
                cigaretteName = cigaretteName,
                totalPrice = totalPrice,
                quantity = quantity,
                date = calendar.timeInMillis
            )
            
            repository.insertRecord(record)
            hideAddRecordDialog()
        }
    }
    
    fun deleteRecord(record: CigaretteRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }
}

class RecordViewModelFactory(private val repository: RecordRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

