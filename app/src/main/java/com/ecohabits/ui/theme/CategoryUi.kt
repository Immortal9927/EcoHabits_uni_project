package com.ecohabits.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.ecohabits.R
import com.ecohabits.domain.model.Category

@get:StringRes
val Category.labelRes: Int
    get() = when (this) {
        Category.MOBILITY -> R.string.category_mobility
        Category.ENERGY -> R.string.category_energy
        Category.CONSUMPTION -> R.string.category_consumption
        Category.NUTRITION -> R.string.category_nutrition
    }

@get:StringRes
val Category.descriptionRes: Int
    get() = when (this) {
        Category.MOBILITY -> R.string.category_mobility_description
        Category.ENERGY -> R.string.category_energy_description
        Category.CONSUMPTION -> R.string.category_consumption_description
        Category.NUTRITION -> R.string.category_nutrition_description
    }

val Category.emoji: String
    get() = when (this) {
        Category.MOBILITY -> "🚲"
        Category.ENERGY -> "💡"
        Category.CONSUMPTION -> "🛍️"
        Category.NUTRITION -> "🥗"
    }

/**
 * Accent colours are dark enough to carry white text in light mode and bright
 * enough to stay visible on the dark surface. Containers are derived with alpha
 * so both themes stay consistent without a second palette.
 */
@Composable
fun Category.accent(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        Category.MOBILITY -> if (dark) Color(0xFF9CC0FF) else Color(0xFF1D4ED8)
        Category.ENERGY -> if (dark) Color(0xFFFFC46B) else Color(0xFFB45309)
        Category.CONSUMPTION -> if (dark) Color(0xFFFFB59B) else Color(0xFFC2410C)
        Category.NUTRITION -> if (dark) Color(0xFF9BE0A5) else Color(0xFF15803D)
    }
}

@Composable
fun Category.container(): Color = accent().copy(alpha = if (isSystemInDarkTheme()) 0.24f else 0.14f)
