package com.openpaperlabs.bolimoli.core.shelf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShelfTest {
    private val one = Shelf.add(emptyList(), "ta", " one two three four five ", 10L)

    @Test
    fun addNamesThePageByItsFirstWords() {
        assertEquals("one two three four", one.single().title)
        assertEquals("one two three four five", one.single().text)
    }

    @Test
    fun theSameTextIsKeptOnce() {
        assertEquals(one, Shelf.add(one, "ta", "one two three four five\n", 20L))
        assertEquals(one, Shelf.add(one, "ta", "  ", 20L))
        assertEquals(2, Shelf.add(one, "hi", "one two three four five", 20L).size)
    }

    @Test
    fun pagesKeptInTheSameMomentGetDifferentIds() {
        val two = Shelf.add(one, "ta", "other", 10L)
        assertEquals(2, two.map { it.id }.toSet().size)
    }

    @Test
    fun renameKeepsANameAndRemoveTakesThePageAway() {
        val id = one.single().id
        val named = Shelf.rename(one, id, "  ", " Class 2 ")
        assertEquals("one two three four", named.single().title)
        assertEquals("Class 2", named.single().label)
        assertTrue(Shelf.remove(named, id).isEmpty())
    }

    @Test
    fun groupsShowOneLanguageNewestFirstWithUnlabelledLast() {
        var pages = Shelf.add(one, "ta", "b", 20L)
        pages = Shelf.add(pages, "ta", "c", 30L)
        pages = Shelf.add(pages, "hi", "d", 40L)
        pages = Shelf.rename(pages, "10", "a", "Class 1")
        val groups = Shelf.grouped(pages, "ta")
        assertEquals(listOf("Class 1", ""), groups.map { it.first })
        assertEquals(listOf("c", "b"), groups[1].second.map { it.text })
    }

    @Test
    fun savedAndReadBack() {
        assertEquals(one, Shelf.decode(Shelf.encode(one)))
        assertTrue(Shelf.decode("not json").isEmpty())
    }
}
