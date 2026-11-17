package com.ecohabits.data.local

import androidx.room.TypeConverter
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.ChallengeStatus

class Converters {

    @TypeConverter
    fun categoryToString(value: Category): String = value.name

    @TypeConverter
    fun stringToCategory(value: String): Category =
        Category.entries.firstOrNull { it.name == value } ?: Category.MOBILITY

    @TypeConverter
    fun statusToString(value: ChallengeStatus): String = value.name

    @TypeConverter
    fun stringToStatus(value: String): ChallengeStatus =
        ChallengeStatus.entries.firstOrNull { it.name == value } ?: ChallengeStatus.AVAILABLE
}
