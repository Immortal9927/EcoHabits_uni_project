package com.ecohabits.domain.model

/**
 * The four habit areas the app tracks.
 *
 * The average daily CO₂ saving is intentionally part of the domain model: it is
 * used for every impact estimate, so there is one source of truth instead of
 * hard-coded values spread across the UI.
 */
enum class Category(val co2KgPerDay: Double) {
    MOBILITY(1.2),
    ENERGY(0.6),
    CONSUMPTION(0.8),
    NUTRITION(1.5)
}
