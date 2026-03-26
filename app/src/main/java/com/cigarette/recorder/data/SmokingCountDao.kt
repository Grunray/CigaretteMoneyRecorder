package com.cigarette.recorder.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SmokingCountDao {
    @Query(
        "SELECT * FROM smoking_count_entries WHERE date >= :startInclusive AND date < :endExclusive ORDER BY date DESC, id DESC"
    )
    fun getInRange(startInclusive: Long, endExclusive: Long): Flow<List<SmokingCountEntry>>

    @Insert
    suspend fun insert(entry: SmokingCountEntry): Long

    @Delete
    suspend fun delete(entry: SmokingCountEntry)
}
