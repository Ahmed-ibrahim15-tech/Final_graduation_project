package com.example.openfin.feature.categories.data

import com.example.openfin.core.database.entity.CategoryEntity
import com.example.openfin.core.network.dto.CategoryDto
import com.example.openfin.data.Category
import com.example.openfin.feature.categories.CategoryVisuals

fun CategoryDto.toEntity() = CategoryEntity(
    id = id,
    categoryName = categoryName,
    categoryType = categoryType,
    isDefault = isDefault,
)

/** Keyed by categoryId so transactions/budgets that reference the id resolve correctly. */
fun CategoryEntity.toUi(): Category {
    val v = CategoryVisuals.of(categoryName)
    return Category(key = id, label = categoryName, icon = v.icon, tone = v.tone)
}
