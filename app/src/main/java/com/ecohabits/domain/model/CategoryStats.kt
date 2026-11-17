package com.ecohabits.domain.model

data class CategoryStats(
    val category: Category,
    val total: Int,
    val completed: Int,
    val active: Int,
    val co2Kg: Double
) {
    val available: Int get() = (total - completed - active).coerceAtLeast(0)
    val completionPercent: Int
        get() = if (total == 0) 0 else completed * 100 / total
}
