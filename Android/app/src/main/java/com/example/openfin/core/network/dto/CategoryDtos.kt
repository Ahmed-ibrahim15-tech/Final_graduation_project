package com.example.openfin.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoriesData(val categories: List<CategoryDto> = emptyList())

@Serializable
data class CategoryDto(
    @SerialName("_id") val id: String,
    val categoryName: String = "",
    val categoryType: String = "expense",
    val isDefault: Boolean = false,
)
