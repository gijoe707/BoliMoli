package com.openpaperlabs.bolimoli.core.premium

import com.openpaperlabs.bolimoli.core.premium.Entitlement.Owned
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EntitlementTest {
    @Test
    fun lifetimeComesBeforeASubscription() {
        assertEquals(Owned.LIFETIME, Entitlement.owned(listOf("plus", "plus_lifetime")))
        assertEquals(Owned.SUBSCRIPTION, Entitlement.owned(listOf("plus")))
        assertEquals(Owned.NOTHING, Entitlement.owned(listOf("something_else")))
    }

    @Test
    fun aSubscriptionStaysOpenOfflineForTwoWeeks() {
        assertTrue(Entitlement.unlocked(Owned.SUBSCRIPTION, 0, Entitlement.OFFLINE_MILLIS))
        assertFalse(Entitlement.unlocked(Owned.SUBSCRIPTION, 0, Entitlement.OFFLINE_MILLIS + 1))
        assertTrue(Entitlement.unlocked(Owned.LIFETIME, 0, Long.MAX_VALUE))
        assertFalse(Entitlement.unlocked(Owned.NOTHING, 0, 0))
    }

    @Test
    fun playPeriodsBecomeDays() {
        assertEquals(7, Entitlement.days("P7D"))
        assertEquals(7, Entitlement.days("P1W"))
        assertEquals(30, Entitlement.days("P1M"))
        assertNull(Entitlement.days(""))
        assertNull(Entitlement.days("7 days"))
    }
}
