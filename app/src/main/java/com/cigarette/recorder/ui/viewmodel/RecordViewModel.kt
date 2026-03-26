package com.cigarette.recorder.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.data.SmokeCountStats
import com.cigarette.recorder.data.SmokingCountEntry
import com.cigarette.recorder.data.StatsData
import com.cigarette.recorder.repository.RecordRepository
import com.cigarette.recorder.util.CalendarDayUtils
import com.cigarette.recorder.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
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
    
    // 添加 / 编辑消费记录弹窗
    private val _showAddRecordDialog = MutableStateFlow(false)
    val showAddRecordDialog: StateFlow<Boolean> = _showAddRecordDialog.asStateFlow()

    private val _editingCigaretteRecord = MutableStateFlow<CigaretteRecord?>(null)
    val editingCigaretteRecord: StateFlow<CigaretteRecord?> = _editingCigaretteRecord.asStateFlow()
    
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
        _editingCigaretteRecord.value = null
        _showAddRecordDialog.value = true
    }

    fun startEditCigaretteRecord(record: CigaretteRecord) {
        _editingCigaretteRecord.value = record
        _showAddRecordDialog.value = true
    }
    
    fun hideAddRecordDialog() {
        _showAddRecordDialog.value = false
        _editingCigaretteRecord.value = null
    }

    fun saveCigaretteRecord(
        existingId: Long?,
        cigaretteName: String,
        totalPrice: Float,
        quantity: Int,
        year: Int,
        month: Int,
        day: Int
    ) {
        viewModelScope.launch {
            val preserveTimeFrom = existingId?.let { id ->
                _editingCigaretteRecord.value?.takeIf { it.id == id }?.date
            }
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                if (preserveTimeFrom != null) {
                    val old = Calendar.getInstance().apply { timeInMillis = preserveTimeFrom }
                    set(Calendar.HOUR_OF_DAY, old.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, old.get(Calendar.MINUTE))
                    set(Calendar.SECOND, old.get(Calendar.SECOND))
                    set(Calendar.MILLISECOND, old.get(Calendar.MILLISECOND))
                } else {
                    set(Calendar.HOUR_OF_DAY, 12)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
            }
            val millis = calendar.timeInMillis
            if (existingId == null) {
                repository.insertRecord(
                    CigaretteRecord(
                        cigaretteName = cigaretteName,
                        totalPrice = totalPrice,
                        quantity = quantity,
                        date = millis
                    )
                )
            } else {
                repository.updateRecord(
                    CigaretteRecord(
                        id = existingId,
                        cigaretteName = cigaretteName,
                        totalPrice = totalPrice,
                        quantity = quantity,
                        date = millis
                    )
                )
            }
            hideAddRecordDialog()
        }
    }

    /** 单击底部 +：今日一条默认消费记录（烟名、1 元、1 包） */
    fun quickAddCigaretteRecord(cigaretteName: String) {
        viewModelScope.launch {
            val year = DateUtils.getCurrentYear()
            val month = DateUtils.getCurrentMonth()
            val day = DateUtils.getCurrentDay()
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            repository.insertRecord(
                CigaretteRecord(
                    cigaretteName = cigaretteName,
                    totalPrice = 1f,
                    quantity = 1,
                    date = calendar.timeInMillis
                )
            )
        }
    }

    /** 单击底部 +：今日 +1 次抽烟（时间为当前时刻，便于列表显示时分秒） */
    fun quickAddSmokingCountOnceToday() {
        viewModelScope.launch {
            repository.insertSmokingCount(
                SmokingCountEntry(date = Calendar.getInstance().timeInMillis, times = 1)
            )
        }
    }
    
    fun deleteRecord(record: CigaretteRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    // ---------- 抽烟次数（新表） ----------

    private val _smokeFilterMode = MutableStateFlow(SmokeFilterMode.SIMPLE)
    val smokeFilterMode: StateFlow<SmokeFilterMode> = _smokeFilterMode.asStateFlow()

    private val _smokeSimpleDaysBack = MutableStateFlow(3)
    val smokeSimpleDaysBack: StateFlow<Int> = _smokeSimpleDaysBack.asStateFlow()

    private val _smokeSimpleEndY = MutableStateFlow(DateUtils.getCurrentYear())
    private val _smokeSimpleEndM = MutableStateFlow(DateUtils.getCurrentMonth())
    private val _smokeSimpleEndD = MutableStateFlow(DateUtils.getCurrentDay())
    val smokeSimpleEndY: StateFlow<Int> = _smokeSimpleEndY.asStateFlow()
    val smokeSimpleEndM: StateFlow<Int> = _smokeSimpleEndM.asStateFlow()
    val smokeSimpleEndD: StateFlow<Int> = _smokeSimpleEndD.asStateFlow()

    private val _smokeDetailEndY = MutableStateFlow(DateUtils.getCurrentYear())
    private val _smokeDetailEndM = MutableStateFlow(DateUtils.getCurrentMonth())
    private val _smokeDetailEndD = MutableStateFlow(DateUtils.getCurrentDay())

    private val defaultDetailStart: Triple<Int, Int, Int> = CalendarDayUtils.addMonths(
        _smokeDetailEndY.value,
        _smokeDetailEndM.value,
        _smokeDetailEndD.value,
        -1
    )

    private val _smokeDetailStartY = MutableStateFlow(defaultDetailStart.first)
    private val _smokeDetailStartM = MutableStateFlow(defaultDetailStart.second)
    private val _smokeDetailStartD = MutableStateFlow(defaultDetailStart.third)
    val smokeDetailStartY: StateFlow<Int> = _smokeDetailStartY.asStateFlow()
    val smokeDetailStartM: StateFlow<Int> = _smokeDetailStartM.asStateFlow()
    val smokeDetailStartD: StateFlow<Int> = _smokeDetailStartD.asStateFlow()
    val smokeDetailEndY: StateFlow<Int> = _smokeDetailEndY.asStateFlow()
    val smokeDetailEndM: StateFlow<Int> = _smokeDetailEndM.asStateFlow()
    val smokeDetailEndD: StateFlow<Int> = _smokeDetailEndD.asStateFlow()

    private val simpleSmokeInputs = combine(
        _smokeSimpleDaysBack,
        _smokeSimpleEndY,
        _smokeSimpleEndM,
        _smokeSimpleEndD
    ) { daysBack, ey, em, ed ->
        SimpleSmokeInputs(daysBack, ey, em, ed)
    }

    private val detailSmokeInputs = combine(
        combine(
            _smokeDetailStartY,
            _smokeDetailStartM,
            _smokeDetailStartD
        ) { sy, sm, sd -> Triple(sy, sm, sd) },
        combine(
            _smokeDetailEndY,
            _smokeDetailEndM,
            _smokeDetailEndD
        ) { ey, em, ed -> Triple(ey, em, ed) }
    ) { start, end ->
        DetailSmokeInputs(start.first, start.second, start.third, end.first, end.second, end.third)
    }

    private val smokeRangeMillis: StateFlow<Pair<Long, Long>> = combine(
        _smokeFilterMode,
        simpleSmokeInputs,
        detailSmokeInputs
    ) { mode, simple, detail ->
        when (mode) {
            SmokeFilterMode.SIMPLE -> rangeForSimple(simple)
            SmokeFilterMode.DETAIL -> rangeForDetail(detail)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = rangeForSimple(SimpleSmokeInputs(3, DateUtils.getCurrentYear(), DateUtils.getCurrentMonth(), DateUtils.getCurrentDay()))
    )

    val smokingCountEntries: StateFlow<List<SmokingCountEntry>> = smokeRangeMillis
        .flatMapLatest { (start, endExclusive) ->
            if (endExclusive <= start) {
                flowOf(emptyList())
            } else {
                repository.getSmokingCountsInRange(start, endExclusive)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val smokeCountStats: StateFlow<SmokeCountStats> = combine(
        smokingCountEntries,
        smokeRangeMillis
    ) { entries, range ->
        val total = entries.sumOf { it.times }
        val days = CalendarDayUtils.inclusiveDayCount(range.first, range.second)
        val avg = if (days > 0) total.toFloat() / days else 0f
        SmokeCountStats(totalTimes = total, daySpan = days, avgTimes = avg)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SmokeCountStats()
    )

    private val _showAddSmokingDialog = MutableStateFlow(false)
    val showAddSmokingDialog: StateFlow<Boolean> = _showAddSmokingDialog.asStateFlow()

    fun setSmokeFilterMode(mode: SmokeFilterMode) {
        _smokeFilterMode.value = mode
    }

    fun setSmokeSimpleDaysBack(days: Int) {
        _smokeSimpleDaysBack.value = days.coerceAtLeast(0)
    }

    fun setSmokeSimpleEndDate(year: Int, month: Int, day: Int) {
        _smokeSimpleEndY.value = year
        _smokeSimpleEndM.value = month
        _smokeSimpleEndD.value = day
    }

    fun setSmokeDetailStartDate(year: Int, month: Int, day: Int) {
        _smokeDetailStartY.value = year
        _smokeDetailStartM.value = month
        _smokeDetailStartD.value = day
    }

    fun setSmokeDetailEndDate(year: Int, month: Int, day: Int) {
        _smokeDetailEndY.value = year
        _smokeDetailEndM.value = month
        _smokeDetailEndD.value = day
    }

    fun clearSmokeFilter() {
        _smokeFilterMode.value = SmokeFilterMode.SIMPLE
        _smokeSimpleDaysBack.value = 3
        val y = DateUtils.getCurrentYear()
        val m = DateUtils.getCurrentMonth()
        val d = DateUtils.getCurrentDay()
        _smokeSimpleEndY.value = y
        _smokeSimpleEndM.value = m
        _smokeSimpleEndD.value = d
        _smokeDetailEndY.value = y
        _smokeDetailEndM.value = m
        _smokeDetailEndD.value = d
        val s = CalendarDayUtils.addMonths(y, m, d, -1)
        _smokeDetailStartY.value = s.first
        _smokeDetailStartM.value = s.second
        _smokeDetailStartD.value = s.third
    }

    fun showAddSmokingDialog() {
        _showAddSmokingDialog.value = true
    }

    fun hideAddSmokingDialog() {
        _showAddSmokingDialog.value = false
    }

    fun addSmokingCount(times: Int, year: Int, month: Int, day: Int) {
        if (times <= 0) return
        viewModelScope.launch {
            repository.insertSmokingCount(
                SmokingCountEntry(date = timestampForSmokingEntry(year, month, day), times = times)
            )
            hideAddSmokingDialog()
        }
    }

    /** 若所选为今天则用当前时分秒，否则用当日 12:00:00（仍落在该日筛选区间内） */
    private fun timestampForSmokingEntry(year: Int, month: Int, day: Int): Long {
        val now = Calendar.getInstance()
        val sameDay =
            now.get(Calendar.YEAR) == year &&
                now.get(Calendar.MONTH) == month - 1 &&
                now.get(Calendar.DAY_OF_MONTH) == day
        return if (sameDay) {
            now.timeInMillis
        } else {
            Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
    }

    fun deleteSmokingCount(entry: SmokingCountEntry) {
        viewModelScope.launch {
            repository.deleteSmokingCount(entry)
        }
    }

    private data class SimpleSmokeInputs(
        val daysBack: Int,
        val endY: Int,
        val endM: Int,
        val endD: Int
    )

    private data class DetailSmokeInputs(
        val startY: Int,
        val startM: Int,
        val startD: Int,
        val endY: Int,
        val endM: Int,
        val endD: Int
    )

    private fun rangeForSimple(s: SimpleSmokeInputs): Pair<Long, Long> {
        val db = s.daysBack.coerceAtLeast(0)
        val endStart = CalendarDayUtils.startOfDayMillis(s.endY, s.endM, s.endD)
        val startCal = Calendar.getInstance().apply {
            timeInMillis = endStart
            add(Calendar.DAY_OF_MONTH, -db)
        }
        val startMs = CalendarDayUtils.startOfDayMillis(
            startCal.get(Calendar.YEAR),
            startCal.get(Calendar.MONTH) + 1,
            startCal.get(Calendar.DAY_OF_MONTH)
        )
        val endExclusive = CalendarDayUtils.endOfDayExclusiveMillis(s.endY, s.endM, s.endD)
        return startMs to endExclusive
    }

    private fun rangeForDetail(d: DetailSmokeInputs): Pair<Long, Long> {
        var sy = d.startY
        var sm = d.startM
        var sd = d.startD
        var ey = d.endY
        var em = d.endM
        var ed = d.endD
        var startMs = CalendarDayUtils.startOfDayMillis(sy, sm, sd)
        val endDayStart = CalendarDayUtils.startOfDayMillis(ey, em, ed)
        if (startMs > endDayStart) {
            val t1 = Triple(sy, sm, sd)
            sy = ey
            sm = em
            sd = ed
            ey = t1.first
            em = t1.second
            ed = t1.third
            startMs = CalendarDayUtils.startOfDayMillis(sy, sm, sd)
        }
        val endExclusive = CalendarDayUtils.endOfDayExclusiveMillis(ey, em, ed)
        return startMs to endExclusive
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

