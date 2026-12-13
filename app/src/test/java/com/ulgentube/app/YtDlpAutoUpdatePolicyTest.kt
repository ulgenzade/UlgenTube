package com.ulgentube.app

import com.ulgentube.app.data.local.SettingsRepository
import com.ulgentube.app.domain.model.YtDlpAutoUpdateInterval
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YtDlpAutoUpdatePolicyTest {

    private val hourMs = 60L * 60L * 1000L
    private val dayMs = 24L * hourMs

    @Test
    fun shouldRunAutoYtDlpUpdate_respectsOffOnFirstInstall() {
        assertFalse(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.OFF,
                lastUpdateAtMs = 0L,
                nowMs = 1_800_000_000_000L
            )
        )
        assertTrue(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.WEEKLY,
                lastUpdateAtMs = 0L,
                nowMs = 1_800_000_000_000L
            )
        )
    }

    @Test
    fun shouldRunAutoYtDlpUpdate_respectsOffDailyAndWeeklyIntervals() {
        val now = 1_800_000_000_000L

        assertFalse(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.OFF,
                lastUpdateAtMs = now - (30L * dayMs),
                nowMs = now
            )
        )

        assertFalse(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.DAILY,
                lastUpdateAtMs = now - (12L * hourMs),
                nowMs = now
            )
        )
        assertTrue(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.DAILY,
                lastUpdateAtMs = now - (25L * hourMs),
                nowMs = now
            )
        )

        assertFalse(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.WEEKLY,
                lastUpdateAtMs = now - (3L * dayMs),
                nowMs = now
            )
        )
        assertTrue(
            SettingsRepository.shouldRunAutoYtDlpUpdate(
                interval = YtDlpAutoUpdateInterval.WEEKLY,
                lastUpdateAtMs = now - (8L * dayMs),
                nowMs = now
            )
        )
    }
}
