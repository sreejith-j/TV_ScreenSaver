package com.ambient.tv.screensaver.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileScheduleTest {
    @Test
    fun overnightWindowWrapsMidnightAndExcludesBoundaries() {
        val nightStart = 22 * 60
        val dayStart = 7 * 60

        assertFalse(ProfileSchedule.isNightProfileActive(nightStart, dayStart, 21 * 60 + 59))
        assertTrue(ProfileSchedule.isNightProfileActive(nightStart, dayStart, nightStart))
        assertTrue(ProfileSchedule.isNightProfileActive(nightStart, dayStart, 2 * 60))
        assertFalse(ProfileSchedule.isNightProfileActive(nightStart, dayStart, dayStart))
    }

    @Test
    fun daytimeWindowWorksWithoutMidnightWrap() {
        assertFalse(ProfileSchedule.isNightProfileActive(8 * 60, 18 * 60, 7 * 60 + 59))
        assertTrue(ProfileSchedule.isNightProfileActive(8 * 60, 18 * 60, 8 * 60))
        assertTrue(ProfileSchedule.isNightProfileActive(8 * 60, 18 * 60, 17 * 60 + 59))
        assertFalse(ProfileSchedule.isNightProfileActive(8 * 60, 18 * 60, 18 * 60))
    }

    @Test
    fun matchingStartTimesDisableNightInterval() {
        assertFalse(ProfileSchedule.isNightProfileActive(540, 540, 540))
    }
}
