package com.cigarette.recorder.repository

import com.cigarette.recorder.data.AppDatabase
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.data.SmokingCountEntry
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class RecordRepository(private val database: AppDatabase) {
    private val dao = database.recordDao()
    private val smokingDao = database.smokingCountDao()

    fun getAllRecords(): Flow<List<CigaretteRecord>> = dao.getAllRecords()

    fun getFilteredRecords(year: Int?, month: Int?, day: Int?): Flow<List<CigaretteRecord>> {
        val calendar = Calendar.getInstance()
        
        // 计算开始和结束时间戳
        val startCalendar = Calendar.getInstance().apply {
            if (year != null) set(Calendar.YEAR, year)
            if (month != null) set(Calendar.MONTH, month - 1) // Calendar月份从0开始
            if (day != null) set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val endCalendar = Calendar.getInstance().apply {
            timeInMillis = startCalendar.timeInMillis
            add(Calendar.DAY_OF_MONTH, 1) // 下一天的开始
        }
        
        val startDate = startCalendar.timeInMillis
        val endDate = endCalendar.timeInMillis
        
        return dao.getRecordsByDateRange(startDate, endDate)
    }

    suspend fun getFilteredRecordsSync(year: Int?, month: Int?, day: Int?): List<CigaretteRecord> {
        val calendar = Calendar.getInstance()
        
        val startCalendar = Calendar.getInstance().apply {
            if (year != null) set(Calendar.YEAR, year)
            if (month != null) set(Calendar.MONTH, month - 1)
            if (day != null) set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val endCalendar = Calendar.getInstance().apply {
            timeInMillis = startCalendar.timeInMillis
            add(Calendar.DAY_OF_MONTH, 1)
        }
        
        val startDate = startCalendar.timeInMillis
        val endDate = endCalendar.timeInMillis
        
        return dao.getRecordsByDateRangeSync(startDate, endDate)
    }

    suspend fun insertRecord(record: CigaretteRecord): Long {
        return dao.insertRecord(record)
    }

    suspend fun updateRecord(record: CigaretteRecord) {
        dao.updateRecord(record)
    }

    suspend fun deleteRecord(record: CigaretteRecord) {
        dao.deleteRecord(record)
    }

    fun getSmokingCountsInRange(startInclusive: Long, endExclusive: Long): Flow<List<SmokingCountEntry>> =
        smokingDao.getInRange(startInclusive, endExclusive)

    suspend fun insertSmokingCount(entry: SmokingCountEntry): Long = smokingDao.insert(entry)

    suspend fun deleteSmokingCount(entry: SmokingCountEntry) {
        smokingDao.delete(entry)
    }
}

