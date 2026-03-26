package com.cigarette.recorder.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CigaretteRecordDao {
    @Query("SELECT * FROM cigarette_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<CigaretteRecord>>

    @Query("SELECT * FROM cigarette_records WHERE date >= :startDate AND date < :endDate ORDER BY date DESC")
    fun getRecordsByDateRange(startDate: Long, endDate: Long): Flow<List<CigaretteRecord>>

    @Query("SELECT * FROM cigarette_records WHERE date >= :startDate AND date < :endDate ORDER BY date DESC")
    suspend fun getRecordsByDateRangeSync(startDate: Long, endDate: Long): List<CigaretteRecord>

    @Insert
    suspend fun insertRecord(record: CigaretteRecord): Long

    @Update
    suspend fun updateRecord(record: CigaretteRecord)

    @Delete
    suspend fun deleteRecord(record: CigaretteRecord)

    @Query("DELETE FROM cigarette_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)
}

