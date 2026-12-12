package com.example

import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.ImpactLevel
import com.example.model.UserRole
import com.example.ui.components.formatCountdown
import com.example.util.calculateHaversineDistanceKm
import com.example.util.getImpactLevel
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
    fun haversine_calculatesDistanceAndImpactLevels() {
        val distKm = calculateHaversineDistanceKm(12.9716, 77.5946, 12.9784, 77.6408)
        assertTrue(distKm in 4.0f..6.5f)
        assertEquals(ImpactLevel.BRONZE, getImpactLevel(20))
        assertEquals(ImpactLevel.SILVER, getImpactLevel(142))
        assertEquals(ImpactLevel.GOLD, getImpactLevel(420))
        assertEquals(ImpactLevel.FOOD_HERO, getImpactLevel(890))
    }

    @Test
    fun roles_and_statuses_are_complete() {
        assertEquals(4, UserRole.entries.size)
        assertEquals(6, DonationStatus.entries.size)
        assertEquals(4, DeliveryStage.entries.size)
    }
}
