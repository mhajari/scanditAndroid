package com.mohsen.shelfwise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedsParserTest {

    @Test
    fun glutenFreeUnderThreeEuros() {
        val n = NeedsParser.parse("Gluten free, under 3 euros")
        assertEquals(setOf("gluten"), n.avoid)
        assertEquals(3.0, n.maxPrice!!, 0.0)
        assertFalse(n.vegan)
    }

    @Test
    fun understandsSeveralWaysOfSayingIt() {
        assertEquals(setOf("gluten"), NeedsParser.parse("gluten-free please").avoid)
        assertEquals(setOf("gluten"), NeedsParser.parse("I'm coeliac").avoid)
        assertEquals(setOf("nuts"), NeedsParser.parse("my son has a nut allergy").avoid)
        assertEquals(setOf("nuts"), NeedsParser.parse("allergic to tree nuts").avoid)
        assertEquals(setOf("milk", "eggs"), NeedsParser.parse("no dairy and no eggs").avoid)
    }

    @Test
    fun veganAndDecimalPrice() {
        val n = NeedsParser.parse("vegan snacks below 2,50")
        assertTrue(n.vegan)
        assertEquals(2.5, n.maxPrice!!, 0.0)
    }

    @Test
    fun mentioningAFoodIsNotAvoidingIt() {
        val n = NeedsParser.parse("I want milk chocolate")
        assertTrue(n.avoid.isEmpty())
        assertNull(n.maxPrice)
    }

    @Test
    fun summaryReadsBack() {
        assertEquals("I heard: no gluten, under 3 €.", NeedsParser.parse("gluten free under 3 euros").summary())
        assertTrue(Needs().isEmpty)
    }
}
