package com.example.openfin.data

import androidx.compose.runtime.mutableStateMapOf

/**
 * Runtime bridge so the UI's `cat(key)` helper resolves REAL backend categories (keyed by
 * categoryId) instead of the old static mock keys. Populated reactively from the Room cache.
 */
object CategoryCatalog {
    private val byId = mutableStateMapOf<String, Category>()

    fun update(categories: List<Category>) {
        byId.clear()
        categories.forEach { byId[it.key] = it }
    }

    fun resolve(key: String): Category =
        byId[key] ?: CATS[key] ?: Category(key, "Uncategorized", "category", "secondary")
}
