package com.ecohabits.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ecohabits.data.local.dao.ChallengeDao
import com.ecohabits.data.local.dao.DayProgressDao
import com.ecohabits.data.local.dao.UserProfileDao
import com.ecohabits.data.local.entity.ChallengeEntity
import com.ecohabits.data.local.entity.DayProgressEntity
import com.ecohabits.data.local.entity.UserProfileEntity

@Database(
    entities = [
        ChallengeEntity::class,
        DayProgressEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class EcoHabitsDatabase : RoomDatabase() {

    abstract fun challengeDao(): ChallengeDao
    abstract fun dayProgressDao(): DayProgressDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        private const val DATABASE_NAME = "ecohabits.db"

        @Volatile
        private var instance: EcoHabitsDatabase? = null

        fun getInstance(context: Context): EcoHabitsDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoHabitsDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}
