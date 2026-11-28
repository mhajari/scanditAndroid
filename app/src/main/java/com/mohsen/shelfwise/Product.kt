package com.mohsen.shelfwise

/** One product on the shelf. */
data class Product(
    val code: String,
    val brand: String,
    val name: String,
    /** Price in euros, or null when the shelf label has no price yet. */
    val price: Double?,
)

/**
 * Our tiny "database": the products printed on the ShelfWise test shelf
 * (project files: demo-roadmap/test-shelf). Hand-made mock data.
 * "Mystery Snack Bar" (2000000000992) is left out on purpose to test unknown products.
 */
object ProductCatalog {
    private val products = listOf(
        Product("2000000000015", "Nordic Crunch", "Rice Crackers Sea Salt", 2.29),
        Product("2000000000022", "Sol Maíz", "Corn Tortilla Chips", 1.99),
        Product("2000000000039", "Tatar Mill", "Buckwheat Pasta", 2.79),
        Product("2000000000046", "Leipomo Koski", "Rye Bread, Wholegrain", 2.49),
        Product("2000000000053", "Morning Field", "Oat Granola Honey", 2.89),
        Product("2000000000060", "Kide", "Wheat Crispbread", 1.79),
        Product("2000000000077", "Pure Valley", "Gluten-free Muesli Premium", 4.95),
        Product("2000000000084", "Kevyt", "Puffed Rice Cakes", null),
        Product("2000000000091", "Sweet Leaf", "Chocolate Cookies GF", 2.59),
        Product("2000000000107", "Old Grain", "Spelt Crackers", 2.19),
        Product("2000000000114", "Saaristo", "Potato Crisps Plain", 1.49),
    ).associateBy { it.code } // barcode -> product

    fun find(code: String?): Product? = code?.let { products[it] }

    val all: Collection<Product> get() = products.values
}
