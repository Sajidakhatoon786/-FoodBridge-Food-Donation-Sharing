package com.example

import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.UserRole
import com.example.ui.components.formatCountdown
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun countdown_marksUrgentUnderOneHour() {
        val now = 1_000_000L
        val (textUrgent, isUrgent) = formatCountdown(now + 45 * 60_000L, now)
        assertTrue(isUrgent)
        assertEquals("45m 00s", textUrgent)

        val (textNormal, notUrgent) = formatCountdown(now + 90 * 60_000L, now)
        assertFalse(notUrgent)
        assertEquals("01h 30m 00s", textNormal)

        val (textExpired, expiredFlag) = formatCountdown(now - 1000L, now)
        assertTrue(expiredFlag)
        assertEquals("Expired", textExpired)
    }

    @Test
    fun roles_and_statuses_are_complete() {
        assertEquals(4, UserRole.entries.size)
        assertEquals(6, DonationStatus.entries.size)
        assertEquals(4, DeliveryStage.entries.size)
    }
}
