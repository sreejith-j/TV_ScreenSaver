package com.ambient.tv.screensaver.data

object ProfileSchedule {
    fun isNightProfileActive(nightStartMinute: Int, dayStartMinute: Int, currentMinute: Int): Boolean {
        val nightStart = nightStartMinute.coerceIn(0, 1439)
        val dayStart = dayStartMinute.coerceIn(0, 1439)
        val now = currentMinute.coerceIn(0, 1439)
        if (nightStart == dayStart) return false
        return if (nightStart < dayStart) {
            now >= nightStart && now < dayStart
        } else {
            now >= nightStart || now < dayStart
        }
    }
}
