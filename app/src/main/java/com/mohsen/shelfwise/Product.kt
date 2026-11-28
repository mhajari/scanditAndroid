package com.mohsen.shelfwise

/** One product on the shelf, with the facts the rules need. */
data class Product(
    val code: String,
    val brand: String,
    val name: String,
    /** Price in euros, or null when the shelf label has no price yet. */
    val price: Double?,
    /** Allergens the product contains, e.g. "gluten", "milk". */
    val allergens: Set<String> = emptySet(),
    /** "May contain traces of ..." */
    val traces: Set<String> = emptySet(),
    /** Pack labels, e.g. "gluten-free", "vegan". */
    val labels: Set<String> = emptySet(),
)

/**
 * Our tiny "database": the products printed on the ShelfWise test shelf
 * (project files: demo-roadmap/test-shelf). Hand-made mock data, not real products.
 * "Mystery Snack Bar" (2000000000992) is left out on purpose to test unknown products.
 */
object ProductCatalog {
    private val products = listOf(
        Product("2000000000015", "Nordic Crunch", "Rice Crackers Sea Salt", 2.29,
            labels = setOf("gluten-free", "vegan")),
        Product("2000000000022", "Sol Maíz", "Corn Tortilla Chips", 1.99,
            traces = setOf("gluten"), labels = setOf("vegan")),
        Product("2000000000039", "Tatar Mill", "Buckwheat Pasta", 2.79,
            labels = setOf("gluten-free", "vegan")),
        Product("2000000000046", "Leipomo Koski", "Rye Bread, Wholegrain", 2.49,
            allergens = setOf("gluten"), labels = setOf("vegan")),
        Product("2000000000053", "Morning Field", "Oat Granola Honey", 2.89,
            allergens = setOf("gluten"), traces = setOf("nuts")),
        Product("2000000000060", "Kide", "Wheat Crispbread", 1.79,
            allergens = setOf("gluten"), labels = setOf("vegan")),
        Product("2000000000077", "Pure Valley", "Gluten-free Muesli Premium", 4.95,
            traces = setOf("nuts"), labels = setOf("gluten-free", "vegan")),
        Product("2000000000084", "Kevyt", "Puffed Rice Cakes", null,
            labels = setOf("gluten-free", "vegan")),
        Product("2000000000091", "Sweet Leaf", "Chocolate Cookies GF", 2.59,
            allergens = setOf("milk", "eggs"), labels = setOf("gluten-free")),
        Product("2000000000107", "Old Grain", "Spelt Crackers", 2.19,
            allergens = setOf("gluten"), labels = setOf("vegan")),
        Product("2000000000114", "Saaristo", "Potato Crisps Plain", 1.49,
            labels = setOf("vegan")),
    ).associateBy { it.code } // barcode -> product

    fun find(code: String?): Product? = code?.let { products[it] }

    val all: Collection<Product> get() = products.values
}
