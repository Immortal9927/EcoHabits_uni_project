package com.ecohabits.ui.navigation

import com.ecohabits.domain.model.Category

object Routes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val CUSTOM_CHALLENGE = "custom"

    const val CATEGORY_ARG = "category"
    const val CHALLENGE_ID_ARG = "challengeId"

    const val CATEGORY_PATTERN = "category/{$CATEGORY_ARG}"
    const val CHALLENGE_PATTERN = "challenge/{$CHALLENGE_ID_ARG}"
    const val PROGRESS_PATTERN = "progress/{$CHALLENGE_ID_ARG}"

    fun category(category: Category): String = "category/${category.name}"
    fun challenge(challengeId: Long): String = "challenge/$challengeId"
    fun progress(challengeId: Long): String = "progress/$challengeId"
}
