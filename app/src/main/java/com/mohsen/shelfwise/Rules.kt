package com.mohsen.shelfwise

/** The verdict for one product. Declared from best to worst, so the "worst" rule wins. */
enum class Status(val label: String) {
    FITS("✅ Fits"),
    CHECK("⚠️ Check the pack"),
    UNKNOWN("❔ No data"),
    AVOID("❌ Avoid"),
}

data class Verdict(val status: Status, val reasons: List<String>)

/**
 * Decides Fits / Check / Avoid from product facts. Deterministic on purpose:
 * missing data is never treated as safe, it gives CHECK.
 */
object Rules {

    fun evaluate(product: Product?, needs: Needs): Verdict {
        if (product == null) {
            return Verdict(Status.UNKNOWN, listOf("Not in our product list. Check the pack."))
        }

        val found = mutableListOf<Pair<Status, String>>()

        for (allergen in needs.avoid.sorted()) {
            when {
                allergen in product.allergens -> found += Status.AVOID to "Contains $allergen"
                allergen in product.traces -> found += Status.CHECK to "May contain traces of $allergen"
                "$allergen-free" in product.labels -> found += Status.FITS to "Labelled $allergen-free"
                else -> found += Status.FITS to "No $allergen listed"
            }
        }

        if (needs.vegan) {
            found += if ("vegan" in product.labels) Status.FITS to "Vegan"
            else Status.CHECK to "Not labelled vegan"
        }

        val price = product.price
        when {
            needs.maxPrice == null && price != null -> found += Status.FITS to "Price ${formatEuro(price)}"
            needs.maxPrice == null -> Unit
            price == null -> found += Status.CHECK to "No price on the shelf label yet"
            price > needs.maxPrice -> found += Status.AVOID to "Price ${formatEuro(price)} is over ${formatEuro(needs.maxPrice)}"
            else -> found += Status.FITS to "Price ${formatEuro(price)}"
        }

        // Overall status = the worst single rule. Deciding reasons are listed first.
        val status = found.maxOfOrNull { it.first } ?: Status.FITS
        val reasons = found.sortedByDescending { it.first }.map { it.second }
        return Verdict(status, reasons)
    }
}
