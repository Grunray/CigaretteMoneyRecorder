package com.cigarette.recorder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "smoking_count_entries")
data class SmokingCountEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** 当天 0 点时间戳（毫秒），与消费记录日期对齐方式一致 */
    val date: Long,
    val times: Int
)
