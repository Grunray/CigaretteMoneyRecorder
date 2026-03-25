package com.cigarette.recorder.data

data class StatsData(
    val recordCount: Int = 0,
    val totalQuantity: Int = 0,
    val totalAmount: Float = 0f,
    val avgQuantity: Float = 0f,
    val avgAmount: Float = 0f,
    val avgUnitPrice: Float = 0f
) {
    companion object {
        fun calculate(records: List<CigaretteRecord>): StatsData {
            if (records.isEmpty()) {
                return StatsData()
            }

            val recordCount = records.size
            val totalQuantity = records.sumOf { it.quantity }
            val totalAmount = records.sumOf { it.totalPrice.toDouble() }.toFloat()
            val avgQuantity = totalQuantity.toFloat() / recordCount
            val avgAmount = totalAmount / recordCount
            val avgUnitPrice = records.sumOf { it.unitPrice.toDouble() }.toFloat() / recordCount

            return StatsData(
                recordCount = recordCount,
                totalQuantity = totalQuantity,
                totalAmount = totalAmount,
                avgQuantity = avgQuantity,
                avgAmount = avgAmount,
                avgUnitPrice = avgUnitPrice
            )
        }
    }
}

