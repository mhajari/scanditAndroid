package com.mohsen.shelfwise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {

    private val glutenFreeUnder3 = NeedsParser.parse("gluten free, under 3 euros")

    private fun statusOf(code: String, needs: Needs = glutenFreeUnder3) =
        Rules.evaluate(ProductCatalog.find(code), needs).status

    @Test
    fun acceptanceExamplesFromIssue4() {
        assertEquals(Status.FITS, statusOf("2000000000015"))   // Rice Crackers: gluten-free, 2.29
        assertEquals(Status.AVOID, statusOf("2000000000060"))  // Wheat Crispbread: gluten
        assertEquals(Status.AVOID, statusOf("2000000000077"))  // GF Muesli: 4.95 is over 3
        assertEquals(Status.UNKNOWN, statusOf("2000000000992")) // Mystery Snack Bar
    }

    @Test
    fun tracesAndMissingPriceGiveCheckNotFits() {
        assertEquals(Status.CHECK, statusOf("2000000000022")) // Corn chips: may contain gluten
        assertEquals(Status.CHECK, statusOf("2000000000084")) // Rice cakes: no price yet
    }

    @Test
    fun avoidReasonComesFirst() {
        val v = Rules.evaluate(ProductCatalog.find("2000000000060"), glutenFreeUnder3)
        assertEquals("Contains gluten", v.reasons.first())
    }

    @Test
    fun overPriceReasonNamesBothPrices() {
        val v = Rules.evaluate(ProductCatalog.find("2000000000077"), glutenFreeUnder3)
        assertTrue(v.reasons.contains("Price 4.95 € is over 3 €"))
    }

    @Test
    fun veganRule() {
        val vegan = NeedsParser.parse("vegan")
        assertEquals(Status.FITS, statusOf("2000000000015", vegan))
        assertEquals(Status.CHECK, statusOf("2000000000053", vegan)) // granola with honey, not labelled vegan
    }

    @Test
    fun noNeedsStillShowsPrice() {
        val v = Rules.evaluate(ProductCatalog.find("2000000000060"), Needs())
        assertEquals(Status.FITS, v.status)
        assertEquals(listOf("Price 1.79 €"), v.reasons)
    }
}
