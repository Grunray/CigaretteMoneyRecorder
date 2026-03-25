package com.cigarette.recorder.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "cigarette_records")
data class CigaretteRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cigaretteName: String,
    val totalPrice: Float,
    val quantity: Int,
    val date: Long // 时间戳
) {
    val unitPrice: Float
        get() = if (quantity > 0) totalPrice / quantity else 0f
}

