package com.mohsen.shelfwise

/** What the shopper asked for, as rules the app can check. */
data class Needs(
    /** Allergens to avoid: "gluten", "milk", "nuts", "eggs", "soy". */
    val avoid: Set<String> = emptySet(),
    val vegan: Boolean = false,
    /** Maximum price in euros, or null for no limit. */
    val maxPrice: Double? = null,
) {
    val isEmpty: Boolean get() = avoid.isEmpty() && !vegan && maxPrice == null

    /** Short read-back so the shopper can check we understood: "I heard: no gluten, under 3 €." */
    fun summary(): String {
        if (isEmpty) return "No needs yet. You can still scan to see product info."
        val parts = avoid.sorted().map { "no $it" }.toMutableList()
        if (vegan) parts += "vegan"
        maxPrice?.let { parts += "under ${formatEuro(it)}" }
        return "I heard: ${parts.joinToString(", ")}."
    }
}

/** Formats 3.0 as "3 €" and 2.5 as "2.50 €". */
fun formatEuro(value: Double): String =
    if (value % 1.0 == 0.0) "${value.toLong()} €" else "%.2f €".format(java.util.Locale.ROOT, value)

/**
 * Turns spoken or typed text into [Needs]. Plain keyword rules, no AI, so it is predictable
 * and works offline. Same approach as the web version's local parser (src/needs.ts).
 */
object NeedsParser {

    private val allergenWords = mapOf(
        "gluten" to listOf("gluten", "wheat"),
        "milk" to listOf("milk", "dairy", "lactose"),
        "nuts" to listOf("nut", "nuts"),
        "eggs" to listOf("egg", "eggs"),
        "soy" to listOf("soy", "soya"),
    )

    private const val NEGATION =
        "(?:no|without|free of|free from|avoid|avoiding|allergic to|allergy to|can'?t eat|cannot eat|not)"

    fun parse(text: String): Needs {
        val t = text.lowercase()
        val avoid = mutableSetOf<String>()
        for ((allergen, words) in allergenWords) {
            if (words.any { mentionsAvoid(t, it) }) avoid += allergen
        }
        if (Regex("coeliac|celiac").containsMatchIn(t)) avoid += "gluten"

        val vegan = Regex("\\bvegan").containsMatchIn(t)

        val price = Regex("(?:under|below|less than|max(?:imum)?|at most|up to)\\s*(\\d+(?:[.,]\\d{1,2})?)")
            .find(t)?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()

        return Needs(avoid = avoid, vegan = vegan, maxPrice = price)
    }

    /** "no nuts", "gluten free", "gluten-free", "nut allergy", "allergic to tree nuts". */
    private fun mentionsAvoid(text: String, word: String): Boolean {
        val w = Regex.escape(word)
        val patterns = listOf(
            Regex("\\b$NEGATION\\s+(?:any\\s+|\\w+\\s+){0,2}$w\\b"),
            Regex("\\b${w}s?[- ]?free\\b"),
            Regex("\\b$w\\w*\\s*(?:allergy|intolerance)"),
        )
        return patterns.any { it.containsMatchIn(text) }
    }
}
