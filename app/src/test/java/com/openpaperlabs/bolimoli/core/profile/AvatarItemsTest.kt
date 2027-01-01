package com.openpaperlabs.bolimoli.core.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarItemsTest {
    @Test
    fun anItemOpensWithEnoughStickers() {
        assertTrue(AvatarItems.unlocked(AvatarItems.NONE, 0))
        assertFalse(AvatarItems.unlocked("bow", 1))
        assertTrue(AvatarItems.unlocked("bow", 2))
        assertFalse(AvatarItems.unlocked("unknown", 99))
    }

    @Test
    fun aWornItemIsSavedAndOlderProfilesStillRead() {
        val dressed = ChildProfile("1", "Mala", "🦁", "ta", "crown")
        val plain = ChildProfile("2", "Ravi", "🐼", "hi")
        assertEquals(listOf(dressed, plain), ProfileLogic.decode(ProfileLogic.encode(listOf(dressed, plain))))
        assertEquals("", ProfileLogic.decode("2:Ravi:x:hi").single().item)
    }
}
