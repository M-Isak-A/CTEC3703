package com.example.cafeapp

data class MenuItem(
    val id: String,
    val name: String,
    val price: Double
)

data class CartLine(
    val item: MenuItem,
    var qty: Int
)

object CartRepository {
    // Define the three items used by your UI
    val items = mapOf(
        "cap" to MenuItem("cap", "Cappuccino", 3.50),
        "cake" to MenuItem("cake", "Chocolate Cake", 4.00),
        "tea" to MenuItem("tea", "Iced Tea", 2.50),
    )

    private val lines = linkedMapOf<String, CartLine>()

    fun add(id: String, qty: Int = 1) {
        val item = items[id] ?: return
        val line = lines[id]
        if (line == null) lines[id] = CartLine(item, qty) else line.qty += qty
    }

    fun dec(id: String) {
        val line = lines[id] ?: return
        line.qty -= 1
        if (line.qty <= 0) lines.remove(id)
    }

    fun remove(id: String) {
        lines.remove(id)
    }

    fun qty(id: String): Int = lines[id]?.qty ?: 0

    fun total(): Double = lines.values.sumOf { it.item.price * it.qty }

    fun snapshot(): List<CartLine> = lines.values.map { it.copy() }

    fun clear() = lines.clear()
}
