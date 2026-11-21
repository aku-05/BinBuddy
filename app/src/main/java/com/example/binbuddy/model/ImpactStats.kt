package com.example.binbuddy.model

import java.util.Calendar

// Owner: Akyikat – numbers shown on the Home and Impact screens
data class ImpactStats(
    val total: Int = 0,
    val recycling: Int = 0,
    val compost: Int = 0,
    val garbage: Int = 0,
    val special: Int = 0,
    val weekCounts: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),   // Monday ... Sunday
    val weekTotal: Int = 0,
    val latest: ScanItem? = null
)

object ImpactCalculator {
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun build(scans: List<ScanItem>): ImpactStats {
        val weekStart = startOfWeek()
        val week = IntArray(7)
        for (scan in scans) {
            if (scan.timestamp >= weekStart) {
                val day = ((scan.timestamp - weekStart) / DAY_MS).toInt()
                if (day in 0..6) week[day]++
            }
        }
        return ImpactStats(
            total = scans.size,
            recycling = scans.count { it.category == BinCategory.RECYCLING },
            compost = scans.count { it.category == BinCategory.COMPOST },
            garbage = scans.count { it.category == BinCategory.GARBAGE },
            special = scans.count { it.category == BinCategory.SPECIAL },
            weekCounts = week.toList(),
            weekTotal = week.sum(),
            latest = scans.firstOrNull()   // list comes newest first
        )
    }

    // 0 = Monday ... 6 = Sunday
    fun todayIndex(): Int {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)  // Sunday = 1 ... Saturday = 7
        return (day + 5) % 7
    }

    private fun startOfWeek(): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -todayIndex())
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
