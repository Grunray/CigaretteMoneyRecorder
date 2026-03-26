package com.cigarette.recorder.util

import java.util.Calendar

object CalendarDayUtils {

    fun startOfDayMillis(year: Int, month1Based: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** 某日结束时刻的下一毫秒（即「不包含」的区间上界） */
    fun endOfDayExclusiveMillis(year: Int, month1Based: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
    }

    /** 含首尾的自然日天数：[startInclusive, endExclusive) */
    fun inclusiveDayCount(startInclusive: Long, endExclusive: Long): Int {
        if (endExclusive <= startInclusive) return 0
        var count = 0
        val cursor = Calendar.getInstance().apply { timeInMillis = startInclusive }
        val end = Calendar.getInstance().apply { timeInMillis = endExclusive }
        while (cursor.before(end)) {
            count++
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }
        return count
    }

    fun addMonths(year: Int, month1Based: Int, day: Int, deltaMonths: Int): Triple<Int, Int, Int> {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.MONTH, deltaMonths)
        }
        return Triple(
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
    }
}
