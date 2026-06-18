package com.example.openfin.feature.categories

/** Maps a backend category NAME to a UI icon + color tone (the backend stores neither). */
data class CategoryVisual(val icon: String, val tone: String)

object CategoryVisuals {
    fun of(name: String): CategoryVisual = when (name.trim().lowercase()) {
        "food", "dining", "restaurants" -> CategoryVisual("restaurant", "pop")
        "groceries" -> CategoryVisual("shopping_cart", "primary")
        "transport", "transportation" -> CategoryVisual("directions_car", "tertiary")
        "shopping" -> CategoryVisual("shopping_bag", "secondary")
        "bills", "bills & utilities", "utilities" -> CategoryVisual("receipt_long", "tertiary")
        "health" -> CategoryVisual("medical_services", "error")
        "entertainment", "fun" -> CategoryVisual("sports_esports", "secondary")
        "salary" -> CategoryVisual("payments", "primary")
        "freelance" -> CategoryVisual("work", "primary")
        "investment" -> CategoryVisual("trending_up", "primary")
        "gift" -> CategoryVisual("card_giftcard", "pop")
        "transfer", "transfers" -> CategoryVisual("swap_horiz", "secondary")
        else -> CategoryVisual("category", "secondary")
    }
}
