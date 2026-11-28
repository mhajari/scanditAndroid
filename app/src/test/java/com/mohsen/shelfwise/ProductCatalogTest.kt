package com.mohsen.shelfwise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductCatalogTest {

    /** EAN-13 check digit: weights 1,3,1,3... over the first 12 digits. */
    private fun isValidEan13(code: String): Boolean {
        if (code.length != 13 || !code.all { it.isDigit() }) return false
        val sum = code.take(12).mapIndexed { i, c -> (c - '0') * if (i % 2 == 0) 1 else 3 }.sum()
        return (10 - sum % 10) % 10 == code.last() - '0'
    }

    @Test
    fun everyShelfBarcodeIsAValidEan13() {
        for (p in ProductCatalog.all) {
            assertTrue("Bad barcode for ${p.name}: ${p.code}", isValidEan13(p.code))
        }
    }

    @Test
    fun findsKnownProduct() {
        assertEquals("Wheat Crispbread", ProductCatalog.find("2000000000060")?.name)
    }

    @Test
    fun mysterySnackBarIsUnknown() {
        assertNull(ProductCatalog.find("2000000000992"))
    }
}
